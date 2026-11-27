package com.aimcode.tilas.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.ThemeMode
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsDataSourceTest {

    // DataStore in-memory: menguji kunci, default, dan mapping tanpa bergantung pada filesystem host.
    private fun newDataSource(): SettingsDataSource = SettingsDataSource(InMemoryPreferencesDataStore())

    @Test
    fun emptyStoreReturnsSpecDefaults() = runTest {
        val settings = newDataSource().settings.first()
        assertEquals(UserSettings(), settings)
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertEquals(false, settings.dynamicColor)
        assertEquals(PaperSize.A4, settings.defaultPaper)
        assertEquals(Quality.MEDIUM, settings.defaultQuality)
        assertEquals(0.25f, settings.lastWatermarkOpacity)
    }

    @Test
    fun writesAreReadBack() = runTest {
        val source = newDataSource()
        source.setThemeMode(ThemeMode.DARK)
        source.setDynamicColor(true)
        source.setAppLanguage(AppLanguage.INDONESIAN)
        source.setDefaultPaper(PaperSize.F4)
        source.setDefaultQuality(Quality.SMALL)

        val settings = source.settings.first()
        assertEquals(ThemeMode.DARK, settings.themeMode)
        assertEquals(true, settings.dynamicColor)
        assertEquals(AppLanguage.INDONESIAN, settings.appLanguage)
        assertEquals(PaperSize.F4, settings.defaultPaper)
        assertEquals(Quality.SMALL, settings.defaultQuality)
    }

    @Test
    fun watermarkOpacityIsClamped() = runTest {
        val source = newDataSource()
        source.setLastWatermark("CPNS", opacity = 0.9f, style = WatermarkStyle.TILED)
        val settings = source.settings.first()
        assertEquals("CPNS", settings.lastWatermarkText)
        assertEquals(UserSettings.MAX_WATERMARK_OPACITY, settings.lastWatermarkOpacity)
        assertEquals(WatermarkStyle.TILED, settings.lastWatermarkStyle)
    }
}

private class InMemoryPreferencesDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())
    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}
