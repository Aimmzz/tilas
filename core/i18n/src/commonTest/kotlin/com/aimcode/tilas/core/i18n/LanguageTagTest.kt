package com.aimcode.tilas.core.i18n

import com.aimcode.tilas.core.model.AppLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LanguageTagTest {
    @Test
    fun indonesianTagsMapToIndonesian() {
        listOf("id", "id-ID", "in", "in_ID", "ID").forEach {
            assertEquals(AppLanguage.INDONESIAN, languageFromTag(it), "tag $it")
        }
    }

    @Test
    fun otherLanguagesFallBackToEnglish() {
        listOf("en", "en-US", "ja-JP", "ms-MY", "", null).forEach {
            assertEquals(AppLanguage.ENGLISH, languageFromTag(it), "tag $it")
        }
    }

    @Test
    fun languageTags() {
        assertNull(AppLanguage.SYSTEM.languageTag())
        assertEquals("id", AppLanguage.INDONESIAN.languageTag())
        assertEquals("en", AppLanguage.ENGLISH.languageTag())
    }
}
