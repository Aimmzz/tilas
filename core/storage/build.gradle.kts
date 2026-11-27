plugins {
    alias(libs.plugins.tilas.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.model)
            implementation(projects.core.common)
        }
    }
}
