package com.aimcode.tilas.core.i18n

import com.aimcode.tilas.core.model.AppLanguage
import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

public actual fun createLocaleController(): LocaleController = StubLocaleController

/**
 * Stub sampai fase iOS. Nanti: simpan ke `AppleLanguages` di NSUserDefaults
 * + dialog "Mulai ulang app untuk menerapkan" (SPEC §8).
 */
private object StubLocaleController : LocaleController {
    private var selected: AppLanguage = AppLanguage.SYSTEM

    override fun current(): AppLanguage = selected

    override fun systemLanguage(): AppLanguage =
        languageFromTag(NSLocale.preferredLanguages.firstOrNull() as? String)

    override fun apply(language: AppLanguage) {
        selected = language
    }
}
