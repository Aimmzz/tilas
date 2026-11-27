package com.aimcode.tilas.core.i18n

import com.aimcode.tilas.core.model.AppLanguage

/**
 * Mengganti bahasa app (SPEC §8). Android: `AppCompatDelegate.setApplicationLocales`
 * (Activity di-recreate otomatis). iOS: stub sampai fase iOS.
 */
public interface LocaleController {
    /** Bahasa yang sedang dipilih di app (SYSTEM kalau mengikuti HP). */
    public fun current(): AppLanguage

    /** Bahasa HP yang dipakai kalau pilihan = SYSTEM. Bahasa selain Indonesia → ENGLISH (fallback). */
    public fun systemLanguage(): AppLanguage

    public fun apply(language: AppLanguage)
}

public expect fun createLocaleController(): LocaleController

/** Tag BCP 47 untuk bahasa yang didukung. */
internal fun AppLanguage.languageTag(): String? = when (this) {
    AppLanguage.SYSTEM -> null
    AppLanguage.INDONESIAN -> "id"
    AppLanguage.ENGLISH -> "en"
}

/** "id"/"in" (kode lama Indonesia) → INDONESIAN; lainnya → ENGLISH. */
internal fun languageFromTag(tag: String?): AppLanguage {
    val language = tag?.substringBefore('-')?.substringBefore('_')?.lowercase()
    return if (language == "id" || language == "in") AppLanguage.INDONESIAN else AppLanguage.ENGLISH
}
