plugins {
    alias(libs.plugins.tilas.kmp.library)
    alias(libs.plugins.tilas.kmp.compose)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.aimcode.tilas.core.i18n"
    generateResClass = always
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            implementation(libs.kotlinx.datetime)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.core)
        }
    }
}
