plugins {
    alias(libs.plugins.tilas.kmp.library)
    alias(libs.plugins.tilas.kmp.compose)
}

// API scanner umum + actual Android (ML Kit, ditambahkan di M4) dan iOS (VisionKit, stub).
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.model)
            implementation(projects.core.common)
        }
    }
}
