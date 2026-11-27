package com.aimcode.tilas.core.common

import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardType
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * Judul & nama file (SPEC §7.3, §7.5).
 *
 * - Judul default: `"Scan d MMM yyyy HH.mm"`, mis. `Scan 26 Nov 2026 16.33`. Mode kartu memakai prefix jenis kartu.
 * - Singkatan bulan mengikuti bahasa app. [AppLanguage.SYSTEM] harus sudah di-resolve pemanggil;
 *   kalau tetap SYSTEM, dipakai bahasa Inggris (bahasa default/fallback app).
 * - Nama yang sudah ada diberi akhiran ` (2)`, ` (3)`, dst. (tidak peka huruf besar/kecil).
 */
public object FileNameFormatter {

    public const val MAX_LENGTH: Int = 80

    private val FORBIDDEN_CHARS = charArrayOf('\\', '/', ':', '*', '?', '"', '<', '>', '|')
    private val WHITESPACE = Regex("\\s+")

    private val MONTHS_ID = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    private val MONTHS_EN = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    public fun defaultTitle(
        instant: Instant,
        timeZone: TimeZone,
        language: AppLanguage,
        cardType: CardType? = null,
    ): String = defaultTitle(instant.toLocalDateTime(timeZone), language, cardType)

    public fun defaultTitle(
        dateTime: LocalDateTime,
        language: AppLanguage,
        cardType: CardType? = null,
    ): String {
        val indonesian = language == AppLanguage.INDONESIAN
        val months = if (indonesian) MONTHS_ID else MONTHS_EN
        val month = months[dateTime.month.ordinal]
        val time = "${dateTime.hour.pad2()}.${dateTime.minute.pad2()}"
        return "${prefix(cardType, indonesian)} ${dateTime.day} $month ${dateTime.year} $time"
    }

    /** Kembalikan [base] kalau belum dipakai, kalau sudah: `base (2)`, `base (3)`, ... */
    public fun uniqueName(base: String, existing: Collection<String>): String {
        val taken = existing.mapTo(HashSet()) { it.lowercase() }
        if (base.lowercase() !in taken) return base
        var n = 2
        while (true) {
            val suffix = " ($n)"
            val candidate = base.take(MAX_LENGTH - suffix.length).trimEnd() + suffix
            if (candidate.lowercase() !in taken) return candidate
            n++
        }
    }

    /** Buang `\ / : * ? " < > |` dan karakter kontrol, rapikan spasi, potong ke [MAX_LENGTH]. Bisa menghasilkan string kosong. */
    public fun sanitize(name: String): String =
        name.replace(WHITESPACE, " ")
            .filterNot { it in FORBIDDEN_CHARS || it.isISOControl() }
            .replace(WHITESPACE, " ")
            .trim()
            .take(MAX_LENGTH)
            .trimEnd()

    /**
     * Saring ketikan nama file secara langsung: buang `\ / : * ? " < > |` dan karakter kontrol, potong ke
     * [MAX_LENGTH]. Spasi di ujung dibiarkan supaya pengguna tetap bisa mengetik spasi; [sanitize] merapikannya.
     */
    public fun filterInput(name: String): String =
        name.filterNot { it in FORBIDDEN_CHARS || it.isISOControl() }.take(MAX_LENGTH)

    private fun prefix(cardType: CardType?, indonesian: Boolean): String = when (cardType) {
        null -> "Scan"
        CardType.KTP -> "KTP"
        CardType.SIM -> "SIM"
        CardType.NPWP -> "NPWP"
        CardType.DEBIT_CREDIT -> if (indonesian) "Debit-Kredit" else "Debit-Credit"
        CardType.OTHER -> if (indonesian) "Kartu" else "Card"
    }

    private fun Int.pad2(): String = toString().padStart(2, '0')
}
