package com.aimcode.tilas.core.domain.usecase.folder

/** Nama folder: dipangkas spasinya, tidak boleh kosong, maksimal [MAX_LENGTH] karakter. */
public object FolderNameRules {
    public const val MAX_LENGTH: Int = 40

    /** Nama yang akan disimpan, atau `null` kalau tidak valid. */
    public fun normalize(name: String): String? = name.trim().take(MAX_LENGTH).trimEnd().ifEmpty { null }
}
