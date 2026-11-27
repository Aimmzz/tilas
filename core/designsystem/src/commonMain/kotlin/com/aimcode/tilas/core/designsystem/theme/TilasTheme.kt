package com.aimcode.tilas.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.aimcode.tilas.core.model.ThemeMode

/** `true` kalau animasi sistem dimatikan (skala animasi 0 / Reduce Motion). */
public val LocalReducedMotion: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }

/** `true` kalau tema yang sedang dipakai gelap (hasil [ThemeMode], bukan tema sistem). */
public val LocalIsDarkTheme: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }

/**
 * Tema Tilas. Kalau [dynamicColor] nyala dan platform mendukung, hanya [ColorScheme] yang diganti;
 * [TilasTokens] (ink, garis, bayangan, stabilo, kertas) tetap dari palet Tilas (SPEC §7.7).
 */
@Composable
public fun TilasTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val dynamicScheme = if (dynamicColor) platformDynamicColorScheme(dark) else null
    val colorScheme = dynamicScheme ?: if (dark) TilasDarkColorScheme else TilasLightColorScheme
    val tokens = if (dark) TilasDarkTokens else TilasLightTokens

    ApplySystemBarStyle(darkTheme = dark)

    CompositionLocalProvider(
        LocalTilasTokens provides tokens,
        LocalTilasExtraTypography provides tilasExtraTypography(),
        LocalReducedMotion provides rememberReducedMotion(),
        LocalIsDarkTheme provides dark,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = tilasTypography(),
            shapes = TilasShapes,
            content = content,
        )
    }
}

/** Akses singkat ke token di luar Material 3: `TilasTheme.tokens.ink`. */
public object TilasTheme {
    public val tokens: TilasTokens
        @Composable @ReadOnlyComposable
        get() = LocalTilasTokens.current

    public val extraTypography: TilasExtraTypography
        @Composable @ReadOnlyComposable
        get() = LocalTilasExtraTypography.current

    public val reducedMotion: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalReducedMotion.current

    public val isDark: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalIsDarkTheme.current
}

/** Android 12+ → skema dari wallpaper; platform lain → `null`. */
@Composable
internal expect fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme?

/** Apakah "Warna dari wallpaper" bisa dipakai di perangkat ini (Android 12+). */
public expect val isDynamicColorAvailable: Boolean

@Composable
internal expect fun rememberReducedMotion(): Boolean

/** Menyesuaikan warna ikon status/navigation bar dengan tema app (bukan tema sistem). */
@Composable
internal expect fun ApplySystemBarStyle(darkTheme: Boolean)
