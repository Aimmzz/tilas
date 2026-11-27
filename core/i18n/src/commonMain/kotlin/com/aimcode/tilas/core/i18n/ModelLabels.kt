package com.aimcode.tilas.core.i18n

import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import org.jetbrains.compose.resources.StringResource

/** Label tampilan untuk enum model. Dipakai bersama oleh beberapa feature (settings, export). */
public val PaperSize.labelRes: StringResource
    get() = when (this) {
        PaperSize.A4 -> Res.string.paper_a4
        PaperSize.F4 -> Res.string.paper_f4
        PaperSize.LETTER -> Res.string.paper_letter
        PaperSize.FIT_IMAGE -> Res.string.paper_fit_image
    }

public val Quality.labelRes: StringResource
    get() = when (this) {
        Quality.SMALL -> Res.string.quality_small
        Quality.MEDIUM -> Res.string.quality_medium
        Quality.ORIGINAL -> Res.string.quality_original
    }

/** Nama bahasa dalam bahasanya sendiri. SYSTEM tidak punya nama (tampilkan bahasa HP). */
public val AppLanguage.nameRes: StringResource?
    get() = when (this) {
        AppLanguage.SYSTEM -> null
        AppLanguage.INDONESIAN -> Res.string.language_name_indonesian
        AppLanguage.ENGLISH -> Res.string.language_name_english
    }

public val FolderColor.labelRes: StringResource
    get() = when (this) {
        FolderColor.PRIMARY -> Res.string.folder_color_primary
        FolderColor.SECONDARY -> Res.string.folder_color_secondary
        FolderColor.TERTIARY -> Res.string.folder_color_tertiary
        FolderColor.EMERALD -> Res.string.folder_color_emerald
    }
