import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register

/**
 * Modul aplikasi Android (AGP 9, Kotlin bawaan — tanpa `org.jetbrains.kotlin.android`).
 * Mengaktifkan R8 di release dan packaging native lib tanpa kompresi (16 KB page size).
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply(libs.pluginId("android-application"))
        pluginManager.apply(libs.pluginId("compose-compiler"))

        extensions.configure<ApplicationExtension> {
            compileSdk = libs.versionInt("android-compileSdk")

            defaultConfig {
                minSdk = libs.versionInt("android-minSdk")
                targetSdk = libs.versionInt("android-targetSdk")
            }

            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }

            buildFeatures {
                compose = true
            }

            packaging {
                jniLibs { useLegacyPackaging = false }
                resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
            }

            buildTypes {
                getByName("release") {
                    isMinifyEnabled = true
                    isShrinkResources = true
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro",
                    )
                }
            }

            lint {
                // targetSdk sengaja = level yang diwajibkan Play (SPEC §2), bukan level tertinggi.
                disable += "OldTargetApi"
                // Ikon app (adaptive + monochrome) dikerjakan di M8.
                disable += "MissingApplicationIcon"
            }
        }

        extensions.configure<ApplicationAndroidComponentsExtension> {
            onVariants { variant ->
                val variantName = variant.name.replaceFirstChar { it.uppercase() }
                val verify = tasks.register<VerifyNoForbiddenPermissionsTask>(
                    "verifyNoForbiddenPermissions$variantName",
                ) {
                    group = "verification"
                    description = "Memastikan manifest $variantName tanpa INTERNET/CAMERA."
                    mergedManifest.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
                    forbiddenPermissions.set(FORBIDDEN_PERMISSIONS)
                    report.set(layout.buildDirectory.file("reports/permissions/${variant.name}.txt"))
                }
                tasks.matching { it.name == "assemble$variantName" || it.name == "check" }
                    .configureEach { dependsOn(verify) }
            }
        }
    }

    private companion object {
        val FORBIDDEN_PERMISSIONS = listOf(
            "android.permission.INTERNET",
            "android.permission.CAMERA",
        )
    }
}
