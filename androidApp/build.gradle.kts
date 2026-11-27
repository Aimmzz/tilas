plugins {
    alias(libs.plugins.tilas.android.application)
}

android {
    namespace = "com.aimcode.tilas"

    defaultConfig {
        applicationId = "com.aimcode.tilas"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        buildConfig = true
    }

    androidResources {
        // Daftar bahasa untuk Setelan bahasa per-app Android 13+ (en + id).
        generateLocaleConfig = true
    }

    buildTypes {
        release {
            // Sementara: release ditandatangani dengan debug key agar gate 16 KB bisa dijalankan lokal.
            // Keystore rilis sungguhan disiapkan di M8.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(projects.shared)
    implementation(projects.core.common)
    implementation(libs.compose.runtime)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)

    // Hanya untuk DebugSeeder (src/debug): isi data contoh tanpa scanner.
    debugImplementation(projects.core.domain)
}
