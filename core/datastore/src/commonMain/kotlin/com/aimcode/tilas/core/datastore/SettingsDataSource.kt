package com.aimcode.tilas.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.model.ThemeMode
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.IOException

/** Setelan app di DataStore Preferences (kunci & default: SPEC §6 "Settings"). */
public class SettingsDataSource(private val dataStore: DataStore<Preferences>) {

    public val settings: Flow<UserSettings> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toUserSettings() }
        .distinctUntilChanged()

    public suspend fun setThemeMode(value: ThemeMode): Unit = put { it[Keys.themeMode] = value.name }

    public suspend fun setDynamicColor(value: Boolean): Unit = put { it[Keys.dynamicColor] = value }

    public suspend fun setAppLanguage(value: AppLanguage): Unit = put { it[Keys.appLanguage] = value.name }

    public suspend fun setDefaultPaper(value: PaperSize): Unit = put { it[Keys.defaultPaper] = value.name }

    public suspend fun setDefaultQuality(value: Quality): Unit = put { it[Keys.defaultQuality] = value.name }

    public suspend fun setSortOrder(value: SortOrder): Unit = put { it[Keys.sortOrder] = value.name }

    public suspend fun setLastWatermark(text: String, opacity: Float, style: WatermarkStyle): Unit = put {
        it[Keys.lastWatermarkText] = text
        it[Keys.lastWatermarkOpacity] = opacity.coerceIn(
            UserSettings.MIN_WATERMARK_OPACITY,
            UserSettings.MAX_WATERMARK_OPACITY,
        )
        it[Keys.lastWatermarkStyle] = style.name
    }

    private suspend fun put(block: (MutablePreferences) -> Unit) {
        dataStore.edit(block)
    }

    internal object Keys {
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val appLanguage = stringPreferencesKey("app_language")
        val defaultPaper = stringPreferencesKey("default_paper")
        val defaultQuality = stringPreferencesKey("default_quality")
        val lastWatermarkText = stringPreferencesKey("last_watermark_text")
        val lastWatermarkOpacity = floatPreferencesKey("last_watermark_opacity")
        val lastWatermarkStyle = stringPreferencesKey("last_watermark_style")
        val sortOrder = stringPreferencesKey("sort_order")
    }

    public companion object {
        public const val FILE_NAME: String = "tilas_settings.preferences_pb"
    }
}

internal fun Preferences.toUserSettings(): UserSettings {
    val defaults = UserSettings()
    return UserSettings(
        themeMode = enumOrDefault(this[SettingsDataSource.Keys.themeMode], defaults.themeMode),
        dynamicColor = this[SettingsDataSource.Keys.dynamicColor] ?: defaults.dynamicColor,
        appLanguage = enumOrDefault(this[SettingsDataSource.Keys.appLanguage], defaults.appLanguage),
        defaultPaper = enumOrDefault(this[SettingsDataSource.Keys.defaultPaper], defaults.defaultPaper),
        defaultQuality = enumOrDefault(this[SettingsDataSource.Keys.defaultQuality], defaults.defaultQuality),
        lastWatermarkText = this[SettingsDataSource.Keys.lastWatermarkText] ?: defaults.lastWatermarkText,
        lastWatermarkOpacity = this[SettingsDataSource.Keys.lastWatermarkOpacity] ?: defaults.lastWatermarkOpacity,
        lastWatermarkStyle = enumOrDefault(this[SettingsDataSource.Keys.lastWatermarkStyle], defaults.lastWatermarkStyle),
        sortOrder = enumOrDefault(this[SettingsDataSource.Keys.sortOrder], defaults.sortOrder),
    )
}

/** Nilai tersimpan yang tidak dikenal (mis. enum dihapus di versi baru) → default. */
private inline fun <reified E : Enum<E>> enumOrDefault(name: String?, default: E): E =
    name?.let { stored -> enumValues<E>().firstOrNull { it.name == stored } } ?: default
