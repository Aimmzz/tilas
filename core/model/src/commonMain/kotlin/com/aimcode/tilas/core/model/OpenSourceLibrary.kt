package com.aimcode.tilas.core.model

/** Library pihak ketiga yang dibundel app, untuk layar Lisensi (SPEC §7.7). */
public data class OpenSourceLibrary(
    val id: String,
    val name: String,
    val version: String?,
    val licenses: List<OpenSourceLicense>,
)

/** Lisensi library. [url] menuju teks lisensi lengkap (dibuka di browser, app sendiri tidak memakai jaringan). */
public data class OpenSourceLicense(val name: String, val url: String?)
