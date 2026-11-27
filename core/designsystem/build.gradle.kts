plugins {
    alias(libs.plugins.tilas.kmp.library)
    alias(libs.plugins.tilas.kmp.compose)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.aimcode.tilas.core.designsystem"
    generateResClass = always
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            implementation(projects.core.i18n)
            implementation(libs.coil.compose)
        }
        androidMain.dependencies {
            implementation(libs.androidx.core)
        }
    }
}
