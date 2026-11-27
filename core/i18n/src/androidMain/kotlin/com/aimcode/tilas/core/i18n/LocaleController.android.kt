package com.aimcode.tilas.core.i18n

import android.content.res.Resources
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.aimcode.tilas.core.model.AppLanguage

public actual fun createLocaleController(): LocaleController = AppCompatLocaleController

/**
 * Bahasa per-app lewat AppCompat. Di API < 33 AppCompat menyimpan pilihan sendiri
 * (`AppLocalesMetadataHolderService` + `autoStoreLocales` di manifest androidApp).
 */
private object AppCompatLocaleController : LocaleController {
    override fun current(): AppLanguage {
        val locales = AppCompatDelegate.getApplicationLocales()
        return if (locales.isEmpty) AppLanguage.SYSTEM else languageFromTag(locales[0]?.toLanguageTag())
    }

    override fun systemLanguage(): AppLanguage =
        languageFromTag(Resources.getSystem().configuration.locales[0]?.toLanguageTag())

    override fun apply(language: AppLanguage) {
        if (language == current()) return
        val locales = language.languageTag()
            ?.let { LocaleListCompat.forLanguageTags(it) }
            ?: LocaleListCompat.getEmptyLocaleList()
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
