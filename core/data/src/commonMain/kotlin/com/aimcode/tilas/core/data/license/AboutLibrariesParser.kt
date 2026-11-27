package com.aimcode.tilas.core.data.license

import com.aimcode.tilas.core.model.OpenSourceLibrary
import com.aimcode.tilas.core.model.OpenSourceLicense
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Membaca JSON hasil plugin AboutLibraries tanpa library runtime-nya (cukup kotlinx.serialization).
 * Artefak yang sama untuk Android dan KMP (mis. "Compose UI" dua kali) digabung per nama + versi.
 */
internal object AboutLibrariesParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(text: String): List<OpenSourceLibrary> {
        val root = json.decodeFromString(Root.serializer(), text)
        return root.libraries
            .map { library ->
                OpenSourceLibrary(
                    id = library.uniqueId,
                    name = library.name?.takeIf { it.isNotBlank() } ?: library.uniqueId,
                    version = library.artifactVersion?.takeIf { it.isNotBlank() },
                    licenses = library.licenses.map { key ->
                        val license = root.licenses[key]
                        OpenSourceLicense(
                            name = license?.name ?: key,
                            url = license?.url?.takeIf { it.isNotBlank() },
                        )
                    },
                )
            }
            .distinctBy { it.name.lowercase() to it.version }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }

    @Serializable
    private class Root(
        val libraries: List<Library> = emptyList(),
        val licenses: Map<String, License> = emptyMap(),
    )

    @Serializable
    private class Library(
        val uniqueId: String,
        val name: String? = null,
        val artifactVersion: String? = null,
        val licenses: List<String> = emptyList(),
    )

    @Serializable
    private class License(val name: String? = null, val url: String? = null)
}
