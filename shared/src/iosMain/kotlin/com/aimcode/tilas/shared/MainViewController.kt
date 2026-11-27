package com.aimcode.tilas.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.aimcode.tilas.core.common.AppInfo
import com.aimcode.tilas.core.data.license.LicenseDataSource
import com.aimcode.tilas.shared.di.initKoin
import org.koin.dsl.module
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

private val koinStarted by lazy {
    val version = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
    initKoin {
        modules(
            module {
                single { AppInfo(versionName = version.orEmpty()) }
                // Belum ada daftar library iOS: layar Lisensi hanya menampilkan lisensi font.
                single { LicenseDataSource { null } }
            },
        )
    }
}

/** Entry point iOS: dipanggil dari `iosApp` (SwiftUI) lewat framework `Shared`. */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    koinStarted
    return ComposeUIViewController { App() }
}
