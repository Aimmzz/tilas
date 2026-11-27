package com.aimcode.tilas.core.data.license

import com.aimcode.tilas.core.model.OpenSourceLicense
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AboutLibrariesParserTest {
    @Test
    fun mapsLicensesAndSortsByName() {
        val libraries = AboutLibrariesParser.parse(SAMPLE)
        assertEquals(listOf("coil", "Compose UI", "okio"), libraries.map { it.name })
        val compose = libraries[1]
        assertEquals("1.9.0", compose.version)
        assertEquals(listOf(OpenSourceLicense(APACHE_NAME, APACHE_URL)), compose.licenses)
    }

    @Test
    fun mergesSameNameAndVersion() {
        val libraries = AboutLibrariesParser.parse(SAMPLE)
        assertEquals(1, libraries.count { it.name == "Compose UI" })
    }

    @Test
    fun unknownLicenseKeyAndMissingNameFallBackToIds() {
        val libraries = AboutLibrariesParser.parse(
            """{"libraries":[{"uniqueId":"a:b","licenses":["MIT"],"extra":1}],"licenses":{}}""",
        )
        val library = libraries.single()
        assertEquals("a:b", library.name)
        assertNull(library.version)
        assertEquals(listOf(OpenSourceLicense("MIT", null)), library.licenses)
    }

    private companion object {
        const val APACHE_NAME = "The Apache License, Version 2.0"
        const val APACHE_URL = "http://www.apache.org/licenses/LICENSE-2.0.txt"
        const val SAMPLE = """
        {
          "libraries": [
            {"uniqueId": "com.squareup.okio:okio", "name": "okio", "artifactVersion": "3.17.0", "licenses": ["Apache-2.0"]},
            {"uniqueId": "androidx.compose.ui:ui-android", "name": "Compose UI", "artifactVersion": "1.9.0", "licenses": ["Apache-2.0"]},
            {"uniqueId": "org.jetbrains.compose.ui:ui", "name": "Compose UI", "artifactVersion": "1.9.0", "licenses": ["Apache-2.0"]},
            {"uniqueId": "io.coil-kt.coil3:coil", "name": "coil", "artifactVersion": "3.3.0", "licenses": ["Apache-2.0"]}
          ],
          "licenses": {
            "Apache-2.0": {"name": "The Apache License, Version 2.0", "url": "http://www.apache.org/licenses/LICENSE-2.0.txt"}
          }
        }
        """
    }
}
