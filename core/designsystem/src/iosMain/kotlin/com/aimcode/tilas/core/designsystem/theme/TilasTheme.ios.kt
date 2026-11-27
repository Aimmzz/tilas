package com.aimcode.tilas.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
internal actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? = null

public actual val isDynamicColorAvailable: Boolean
    get() = false

@Composable
internal actual fun rememberReducedMotion(): Boolean = remember { UIAccessibilityIsReduceMotionEnabled() }

@Composable
internal actual fun ApplySystemBarStyle(darkTheme: Boolean) {
    // iOS: gaya status bar diatur dari iosApp (fase iOS).
}
