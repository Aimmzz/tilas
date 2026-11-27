plugins {
    alias(libs.plugins.tilas.kmp.library)
    alias(libs.plugins.tilas.kmp.compose)
}

// API scanner umum + actual Android (ML Kit Document Scanner lewat Play services) dan iOS (stub).
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.model)
            api(projects.core.common)
        }
        androidMain.dependencies {
            implementation(libs.mlkit.document.scanner)
            implementation(libs.androidx.activity.compose)
        }
    }
}
