package com.aimcode.tilas.core.common

import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardType
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class FileNameFormatterTest {

    private val nov26 = LocalDateTime(2026, 11, 26, 16, 33)

    @Test
    fun defaultTitleEnglishAndIndonesian() {
        assertEquals("Scan 26 Nov 2026 16.33", FileNameFormatter.defaultTitle(nov26, AppLanguage.ENGLISH))
        assertEquals("Scan 26 Nov 2026 16.33", FileNameFormatter.defaultTitle(nov26, AppLanguage.INDONESIAN))
    }

    @Test
    fun monthAbbreviationFollowsLanguage() {
        val may = LocalDateTime(2026, 5, 3, 7, 5)
        val aug = LocalDateTime(2026, 8, 17, 9, 0)
        val dec = LocalDateTime(2026, 12, 31, 23, 59)
        assertEquals("Scan 3 Mei 2026 07.05", FileNameFormatter.defaultTitle(may, AppLanguage.INDONESIAN))
        assertEquals("Scan 3 May 2026 07.05", FileNameFormatter.defaultTitle(may, AppLanguage.ENGLISH))
        assertEquals("Scan 17 Agu 2026 09.00", FileNameFormatter.defaultTitle(aug, AppLanguage.INDONESIAN))
        assertEquals("Scan 17 Aug 2026 09.00", FileNameFormatter.defaultTitle(aug, AppLanguage.ENGLISH))
        assertEquals("Scan 31 Des 2026 23.59", FileNameFormatter.defaultTitle(dec, AppLanguage.INDONESIAN))
        assertEquals("Scan 31 Dec 2026 23.59", FileNameFormatter.defaultTitle(dec, AppLanguage.ENGLISH))
    }

    @Test
    fun allIndonesianMonths() {
        val expected = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        expected.forEachIndexed { i, month ->
            val title = FileNameFormatter.defaultTitle(LocalDateTime(2026, i + 1, 1, 0, 0), AppLanguage.INDONESIAN)
            assertEquals("Scan 1 $month 2026 00.00", title)
        }
    }

    @Test
    fun systemLanguageFallsBackToEnglish() {
        val oct = LocalDateTime(2026, 10, 1, 8, 0)
        assertEquals("Scan 1 Oct 2026 08.00", FileNameFormatter.defaultTitle(oct, AppLanguage.SYSTEM))
    }

    @Test
    fun cardPrefixes() {
        assertEquals("KTP 26 Nov 2026 16.33", FileNameFormatter.defaultTitle(nov26, AppLanguage.INDONESIAN, CardType.KTP))
        assertEquals("SIM 26 Nov 2026 16.33", FileNameFormatter.defaultTitle(nov26, AppLanguage.ENGLISH, CardType.SIM))
        assertEquals("NPWP 26 Nov 2026 16.33", FileNameFormatter.defaultTitle(nov26, AppLanguage.ENGLISH, CardType.NPWP))
        assertEquals(
            "Debit-Kredit 26 Nov 2026 16.33",
            FileNameFormatter.defaultTitle(nov26, AppLanguage.INDONESIAN, CardType.DEBIT_CREDIT),
        )
        assertEquals(
            "Debit-Credit 26 Nov 2026 16.33",
            FileNameFormatter.defaultTitle(nov26, AppLanguage.ENGLISH, CardType.DEBIT_CREDIT),
        )
        assertEquals("Kartu 26 Nov 2026 16.33", FileNameFormatter.defaultTitle(nov26, AppLanguage.INDONESIAN, CardType.OTHER))
        assertEquals("Card 26 Nov 2026 16.33", FileNameFormatter.defaultTitle(nov26, AppLanguage.ENGLISH, CardType.OTHER))
    }

    @Test
    fun instantIsConvertedWithTimeZone() {
        // 09.33 UTC = 16.33 WIB (UTC+7).
        val instant = Instant.parse("2026-11-26T09:33:00Z")
        val title = FileNameFormatter.defaultTitle(instant, TimeZone.of("Asia/Jakarta"), AppLanguage.INDONESIAN)
        assertEquals("Scan 26 Nov 2026 16.33", title)
    }

    @Test
    fun uniqueNameKeepsFreeName() {
        assertEquals("Scan A", FileNameFormatter.uniqueName("Scan A", listOf("Scan B")))
        assertEquals("Scan A", FileNameFormatter.uniqueName("Scan A", emptyList()))
    }

    @Test
    fun uniqueNameAddsNextFreeSuffix() {
        assertEquals("Scan A (2)", FileNameFormatter.uniqueName("Scan A", listOf("Scan A")))
        assertEquals("Scan A (3)", FileNameFormatter.uniqueName("Scan A", listOf("Scan A", "Scan A (2)")))
        assertEquals("Scan A (2)", FileNameFormatter.uniqueName("Scan A", listOf("Scan A", "Scan A (3)")))
    }

    @Test
    fun uniqueNameIgnoresCase() {
        assertEquals("ktp (2)", FileNameFormatter.uniqueName("ktp", listOf("KTP")))
    }

    @Test
    fun uniqueNameStaysWithinMaxLength() {
        val long = "a".repeat(FileNameFormatter.MAX_LENGTH)
        val result = FileNameFormatter.uniqueName(long, listOf(long))
        assertEquals(FileNameFormatter.MAX_LENGTH, result.length)
        assertEquals(" (2)", result.takeLast(4))
    }

    @Test
    fun sanitizeRemovesForbiddenCharacters() {
        assertEquals("ab cd efgh", FileNameFormatter.sanitize("a\\b/ c:d*  e?f\"g<>h|"))
        assertEquals("Surat Lamaran", FileNameFormatter.sanitize("  Surat\tLamaran\n "))
        assertEquals("", FileNameFormatter.sanitize("/:*?"))
    }

    @Test
    fun sanitizeLimitsLength() {
        val result = FileNameFormatter.sanitize("x".repeat(120))
        assertEquals(FileNameFormatter.MAX_LENGTH, result.length)
    }
}
