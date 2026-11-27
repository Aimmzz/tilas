package com.aimcode.tilas

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.aimcode.tilas.shared.App

/** `AppCompatActivity` wajib untuk bahasa per-app (`AppCompatDelegate.setApplicationLocales`). */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash Theme.Tilas.Starting, lalu tema kembali ke Theme.Tilas (SPEC §14).
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}
