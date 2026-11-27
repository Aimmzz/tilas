import javax.xml.parsers.DocumentBuilderFactory
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.w3c.dom.Element

/**
 * Menggagalkan build kalau manifest hasil merge (app + semua dependency) meminta izin terlarang.
 * Aturan keras Tilas: tidak ada `INTERNET` dan `CAMERA`.
 */
@CacheableTask
abstract class VerifyNoForbiddenPermissionsTask : DefaultTask() {

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:Input
    abstract val forbiddenPermissions: ListProperty<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun verify() {
        val document = DocumentBuilderFactory.newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(mergedManifest.get().asFile)

        val requested = PERMISSION_TAGS.flatMap { tag ->
            val nodes = document.getElementsByTagName(tag)
            (0 until nodes.length).map { (nodes.item(it) as Element).getAttributeNS(ANDROID_NS, "name") }
        }.toSortedSet()

        val violations = requested.intersect(forbiddenPermissions.get().toSet())
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(requested.joinToString(separator = "\n", postfix = "\n"))
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                "Manifest hasil merge meminta izin terlarang: ${violations.joinToString()}. " +
                    "Cari dependency yang membawanya (lihat manifest-merger report) dan hapus.",
            )
        }
    }

    private companion object {
        const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
        val PERMISSION_TAGS = listOf("uses-permission", "uses-permission-sdk-23")
    }
}
