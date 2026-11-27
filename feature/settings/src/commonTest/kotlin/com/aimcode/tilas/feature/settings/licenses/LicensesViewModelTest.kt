package com.aimcode.tilas.feature.settings.licenses

import app.cash.turbine.test
import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.LicenseRepository
import com.aimcode.tilas.core.domain.usecase.about.GetOpenSourceLibrariesUseCase
import com.aimcode.tilas.core.model.OpenSourceLibrary
import com.aimcode.tilas.core.model.OpenSourceLicense
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LicensesViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(result: Result<List<OpenSourceLibrary>, AppError>) =
        LicensesViewModel(GetOpenSourceLibrariesUseCase(object : LicenseRepository {
            override suspend fun libraries() = result
        }))

    @Test
    fun loadsLibraries() {
        val state = viewModel(Result.Success(listOf(Okio))).state.value
        assertFalse(state.isLoading)
        assertEquals(listOf(Okio), state.libraries)
    }

    @Test
    fun failureShowsEmptyListInsteadOfSpinner() {
        val state = viewModel(Result.Failure(AppError.Unknown(null))).state.value
        assertFalse(state.isLoading)
        assertTrue(state.libraries.isEmpty())
    }

    @Test
    fun openLibraryEmitsFirstLicenseUrl() = runTest {
        val viewModel = viewModel(Result.Success(listOf(Okio)))
        viewModel.effects.test {
            viewModel.onAction(LicensesAction.OpenLibrary(Okio))
            assertEquals(LicensesEffect.OpenUrl(APACHE_URL), awaitItem())
            viewModel.onAction(LicensesAction.OpenLibrary(Okio.copy(licenses = listOf(OpenSourceLicense("Custom", null)))))
            expectNoEvents()
        }
    }

    @Test
    fun fontLicenseDialogToggles() {
        val viewModel = viewModel(Result.Success(emptyList()))
        viewModel.onAction(LicensesAction.ShowFontLicense)
        assertTrue(viewModel.state.value.showFontLicense)
        viewModel.onAction(LicensesAction.DismissFontLicense)
        assertFalse(viewModel.state.value.showFontLicense)
    }

    private companion object {
        const val APACHE_URL = "https://www.apache.org/licenses/LICENSE-2.0"
        val Okio = OpenSourceLibrary("com.squareup.okio:okio", "okio", "3.17.0", listOf(OpenSourceLicense("Apache-2.0", APACHE_URL)))
    }
}
