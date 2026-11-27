plugins {
    alias(libs.plugins.tilas.kmp.library)
}

// Interface repository + use case. Bebas Android, Compose, dan Room.
kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            api(projects.core.common)
        }
    }
}
