package com.aimcode.tilas.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class FileSizeFormatterTest {

    @Test
    fun formatsWithLocaleSeparator() {
        assertEquals("1,2 MB", FileSizeFormatter.format(1_234_567, ','))
        assertEquals("1.2 MB", FileSizeFormatter.format(1_234_567, '.'))
    }

    @Test
    fun picksUnitBySize() {
        assertEquals("0 B", FileSizeFormatter.format(-5, ','))
        assertEquals("999 B", FileSizeFormatter.format(999, ','))
        assertEquals("420 KB", FileSizeFormatter.format(420_400, ','))
        assertEquals("1 KB", FileSizeFormatter.format(1_000, ','))
        assertEquals("4 MB", FileSizeFormatter.format(3_960_000, ','))
        assertEquals("2,5 GB", FileSizeFormatter.format(2_500_000_000, ','))
    }

    @Test
    fun fileNameInputDropsForbiddenCharactersButKeepsSpaces() {
        assertEquals("KTP Budi ", FileNameFormatter.filterInput("KTP /Budi: "))
        assertEquals(FileNameFormatter.MAX_LENGTH, FileNameFormatter.filterInput("a".repeat(100)).length)
    }
}
