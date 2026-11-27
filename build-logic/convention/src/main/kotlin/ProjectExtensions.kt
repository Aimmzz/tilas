import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.lib(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow { IllegalArgumentException("Library '$alias' tidak ada di libs.versions.toml") }

internal fun VersionCatalog.versionInt(alias: String): Int =
    findVersion(alias).orElseThrow { IllegalArgumentException("Versi '$alias' tidak ada di libs.versions.toml") }
        .requiredVersion.toInt()

internal fun VersionCatalog.pluginId(alias: String): String =
    findPlugin(alias).orElseThrow { IllegalArgumentException("Plugin '$alias' tidak ada di libs.versions.toml") }
        .get().pluginId

/** `:core:model` → `com.aimcode.tilas.core.model` (namespace Android unik per modul). */
internal val Project.tilasNamespace: String
    get() = "com.aimcode.tilas" + path.replace(':', '.').replace('-', '_')

internal val Project.isCoreModule: Boolean
    get() = path.startsWith(":core:")
