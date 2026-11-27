package com.aimcode.tilas.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.aimcode.tilas.shared.di.initKoin
import platform.UIKit.UIViewController

private val koinStarted by lazy { initKoin() }

/** Entry point iOS: dipanggil dari `iosApp` (SwiftUI) lewat framework `Shared`. */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    koinStarted
    return ComposeUIViewController { App() }
}
