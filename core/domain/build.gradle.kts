plugins {
    alias(libs.plugins.tilas.kmp.library)
}

// Interface repository + use case. Bebas Android, Compose, dan Room (Koin core = Kotlin murni).
kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            api(projects.core.common)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
        }
    }
}
