package com.aimcode.tilas.feature.settings

import app.cash.turbine.test
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.AppInfo
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.SettingsRepository
import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetAppLanguageUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDefaultPaperUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDefaultQualityUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDynamicColorUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetThemeModeUseCase
import com.aimcode.tilas.core.i18n.LocaleController
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.model.ThemeMode
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val repository = FakeSettingsRepository()
    private val localeController = FakeLocaleController()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = SettingsViewModel(
        observeSettings = ObserveSettingsUseCase(repository),
        setThemeMode = SetThemeModeUseCase(repository),
        setDynamicColor = SetDynamicColorUseCase(repository),
        setAppLanguage = SetAppLanguageUseCase(repository),
        setDefaultPaper = SetDefaultPaperUseCase(repository),
        setDefaultQuality = SetDefaultQualityUseCase(repository),
        localeController = localeController,
        appInfo = AppInfo(versionName = "1.2.3"),
        clock = object : Clock {
            override fun now(): Instant = Instant.parse("2026-05-03T00:05:00Z")
        },
    )

    @Test
    fun stateReflectsStoredSettings() = runTest {
        repository.settings.value = UserSettings(
            themeMode = ThemeMode.DARK,
            dynamicColor = true,
            defaultPaper = PaperSize.F4,
            defaultQuality = Quality.SMALL,
        )
        viewModel().state.test {
            val state = awaitItem()
            assertEquals(ThemeMode.DARK, state.themeMode)
            assertEquals(true, state.dynamicColor)
            assertEquals(PaperSize.F4, state.defaultPaper)
            assertEquals(Quality.SMALL, state.defaultQuality)
            assertEquals("1.2.3", state.appVersion)
            assertEquals(AppLanguage.INDONESIAN, state.systemLanguage)
        }
    }

    @Test
    fun defaultsMatchSpec() = runTest {
        viewModel().state.test {
            val state = awaitItem()
            assertEquals(ThemeMode.SYSTEM, state.themeMode)
            assertEquals(false, state.dynamicColor)
            assertEquals(PaperSize.A4, state.defaultPaper)
            assertEquals(Quality.MEDIUM, state.defaultQuality)
            assertNull(state.dialog)
        }
    }

    @Test
    fun selectingThemePersistsAndUpdatesState() = runTest {
        val vm = viewModel()
        vm.state.test {
            awaitItem()
            vm.onAction(SettingsAction.SelectTheme(ThemeMode.LIGHT))
            assertEquals(ThemeMode.LIGHT, awaitItem().themeMode)
            assertEquals(ThemeMode.LIGHT, repository.settings.value.themeMode)
        }
    }

    @Test
    fun selectingLanguagePersistsAndAppliesLocale() = runTest {
        val vm = viewModel()
        vm.state.test {
            awaitItem()
            vm.onAction(SettingsAction.SelectLanguage(AppLanguage.ENGLISH))
            assertEquals(AppLanguage.ENGLISH, awaitItem().language)
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(AppLanguage.ENGLISH, repository.settings.value.appLanguage)
        assertEquals(listOf(AppLanguage.ENGLISH), localeController.applied)
    }

    @Test
    fun fileNameExampleFollowsResolvedLanguage() = runTest {
        val vm = viewModel()
        vm.state.test {
            // SYSTEM → bahasa HP (fake: Indonesia). Bulan Mei di zona waktu mana pun.
            val system = awaitItem().fileNameExample
            assertTrue(system.startsWith("Scan ") && system.contains(" Mei 2026 "), system)
            vm.onAction(SettingsAction.SelectLanguage(AppLanguage.ENGLISH))
            val english = awaitItem().fileNameExample
            assertTrue(english.contains(" May 2026 "), english)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun selectingCurrentLanguageDoesNothing() = runTest {
        viewModel().onAction(SettingsAction.SelectLanguage(AppLanguage.SYSTEM))
        assertEquals(emptyList(), localeController.applied)
    }

    @Test
    fun choosingPaperClosesDialogAndPersists() = runTest {
        val vm = viewModel()
        vm.state.test {
            awaitItem()
            vm.onAction(SettingsAction.ShowDialog(SettingsDialog.PAPER))
            assertEquals(SettingsDialog.PAPER, awaitItem().dialog)
            vm.onAction(SettingsAction.SelectPaper(PaperSize.LETTER))
            val state = expectMostRecentItem()
            assertNull(state.dialog)
            assertEquals(PaperSize.LETTER, state.defaultPaper)
        }
    }

    @Test
    fun failedWriteEmitsSaveError() = runTest {
        repository.failWrites = true
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(SettingsAction.SetDynamicColor(true))
            assertEquals(SettingsEffect.ShowSaveError, awaitItem())
        }
    }
}

private class FakeSettingsRepository : SettingsRepository {
    override val settings = MutableStateFlow(UserSettings())
    var failWrites = false

    private fun write(change: (UserSettings) -> UserSettings): Result<Unit, AppError> {
        if (failWrites) return Result.Failure(AppError.Unknown())
        settings.update(change)
        return Result.Success(Unit)
    }

    override suspend fun setThemeMode(mode: ThemeMode) = write { it.copy(themeMode = mode) }
    override suspend fun setDynamicColor(enabled: Boolean) = write { it.copy(dynamicColor = enabled) }
    override suspend fun setAppLanguage(language: AppLanguage) = write { it.copy(appLanguage = language) }
    override suspend fun setDefaultPaper(paper: PaperSize) = write { it.copy(defaultPaper = paper) }
    override suspend fun setDefaultQuality(quality: Quality) = write { it.copy(defaultQuality = quality) }
    override suspend fun setSortOrder(order: SortOrder) = write { it.copy(sortOrder = order) }
    override suspend fun setLastWatermark(options: WatermarkOptions) = write {
        it.copy(lastWatermarkText = options.text, lastWatermarkOpacity = options.opacity, lastWatermarkStyle = options.style)
    }
}

private class FakeLocaleController : LocaleController {
    val applied = mutableListOf<AppLanguage>()
    override fun current(): AppLanguage = applied.lastOrNull() ?: AppLanguage.SYSTEM
    override fun systemLanguage(): AppLanguage = AppLanguage.INDONESIAN
    override fun apply(language: AppLanguage) {
        applied += language
    }
}
