package com.aimcode.tilas.core.domain.usecase.folder

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FolderNameRulesTest {
    @Test
    fun trimsAndRejectsBlank() {
        assertEquals("Kantor", FolderNameRules.normalize("  Kantor "))
        assertNull(FolderNameRules.normalize("   "))
        assertNull(FolderNameRules.normalize(""))
    }

    @Test
    fun limitsLength() {
        assertEquals(FolderNameRules.MAX_LENGTH, FolderNameRules.normalize("k".repeat(100))?.length)
    }
}
