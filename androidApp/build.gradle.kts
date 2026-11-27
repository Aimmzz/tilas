import java.util.Properties

plugins {
    alias(libs.plugins.tilas.android.application)
    // Daftar lisensi open source (SPEC §7.7): JSON dibuat saat build ke R.raw.aboutlibraries.
    alias(libs.plugins.aboutlibraries.android)
}

aboutLibraries {
    // Tanpa jaringan saat build; teks lisensi dari data SPDX bawaan plugin.
    offlineMode = true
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

    // Keystore rilis dibaca dari keystore.properties (di-.gitignore, dibuat sendiri oleh pemilik app):
    // storeFile, storePassword, keyAlias, keyPassword. Tanpa file itu, release memakai debug key
    // supaya gate 16 KB tetap bisa dijalankan lokal; build seperti itu tidak boleh diunggah ke Play.
    val keystoreFile = rootProject.file("keystore.properties")
    val releaseSigning = if (keystoreFile.exists()) {
        val keystore = Properties().apply { keystoreFile.inputStream().use(::load) }
        signingConfigs.create("release") {
            storeFile = rootProject.file(keystore.getProperty("storeFile"))
            storePassword = keystore.getProperty("storePassword")
            keyAlias = keystore.getProperty("keyAlias")
            keyPassword = keystore.getProperty("keyPassword")
        }
    } else {
        signingConfigs.getByName("debug")
    }

    buildTypes {
        release {
            signingConfig = releaseSigning
        }
    }
}

dependencies {
    implementation(projects.shared)
    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(libs.compose.runtime)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.splashscreen)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)

    // Hanya untuk DebugSeeder (src/debug): isi data contoh tanpa scanner.
    debugImplementation(projects.core.domain)
}
