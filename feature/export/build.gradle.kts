plugins {
    alias(libs.plugins.tilas.kmp.feature)
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            // Peluncur izin tulis untuk Android 8–9 (SPEC §7.5).
            implementation(libs.androidx.activity.compose)
        }
    }
}
