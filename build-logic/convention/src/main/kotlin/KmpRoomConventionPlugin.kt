import androidx.room.gradle.RoomExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Room KMP + KSP (tanpa kapt). Schema diekspor ke `schemas/`. */
class KmpRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("ksp"))
        pluginManager.apply(libs.pluginId("room"))

        extensions.configure<RoomExtension> {
            schemaDirectory("$projectDir/schemas")
        }

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.commonMain.dependencies {
                implementation(libs.lib("androidx-room-runtime"))
                implementation(libs.lib("androidx-sqlite-bundled"))
            }
        }

        dependencies {
            val compiler = libs.lib("androidx-room-compiler")
            add("kspAndroid", compiler)
            add("kspIosArm64", compiler)
            add("kspIosSimulatorArm64", compiler)
        }
    }
}
