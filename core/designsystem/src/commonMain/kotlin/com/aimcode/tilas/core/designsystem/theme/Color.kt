package com.aimcode.tilas.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Nilai di file ini adalah kontrak dari DESIGN.md §2.3. Jangan diubah tanpa mengubah DESIGN.

public val TilasLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF2E3FA3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF0B1660),
    secondary = Color(0xFFF5B000),
    onSecondary = Color(0xFF141B3D),
    secondaryContainer = Color(0xFFFFE7A8),
    onSecondaryContainer = Color(0xFF4A3A00),
    tertiary = Color(0xFFB8401F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9CC),
    onTertiaryContainer = Color(0xFF5C1A08),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8EC),
    onBackground = Color(0xFF141B3D),
    surface = Color(0xFFFFF8EC),
    onSurface = Color(0xFF141B3D),
    surfaceVariant = Color(0xFFECE6D8),
    onSurfaceVariant = Color(0xFF454B6B),
    outline = Color(0xFF141B3D),
    outlineVariant = Color(0xFFC3C7DA),
    inverseSurface = Color(0xFF2A2D45),
    inverseOnSurface = Color(0xFFF4F1EA),
    inversePrimary = Color(0xFFBAC3FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFBF3),
    surfaceContainer = Color(0xFFFFF1D6),
    surfaceContainerHigh = Color(0xFFFFEBC7),
    surfaceContainerHighest = Color(0xFFFFE4B8),
    scrim = Color(0xFF000000),
)

public val TilasDarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFBAC3FF),
    onPrimary = Color(0xFF0B1660),
    primaryContainer = Color(0xFF2A3990),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFFFFC94D),
    onSecondary = Color(0xFF141B3D),
    secondaryContainer = Color(0xFF4A3A00),
    onSecondaryContainer = Color(0xFFFFE7A8),
    tertiary = Color(0xFFFFB59F),
    onTertiary = Color(0xFF5C1A08),
    tertiaryContainer = Color(0xFF5C2414),
    onTertiaryContainer = Color(0xFFFFDBD0),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF14162B),
    onBackground = Color(0xFFECEDF8),
    surface = Color(0xFF14162B),
    onSurface = Color(0xFFECEDF8),
    surfaceVariant = Color(0xFF2A2D4D),
    onSurfaceVariant = Color(0xFFB7BBD6),
    outline = Color(0xFFC9CDEB),
    outlineVariant = Color(0xFF3A3E63),
    inverseSurface = Color(0xFFECEDF8),
    inverseOnSurface = Color(0xFF2A2D45),
    inversePrimary = Color(0xFF2E3FA3),
    surfaceContainerLowest = Color(0xFF0F1124),
    surfaceContainerLow = Color(0xFF181A31),
    surfaceContainer = Color(0xFF1A1C36),
    surfaceContainerHigh = Color(0xFF1E2140),
    surfaceContainerHighest = Color(0xFF262A4D),
    scrim = Color(0xFF000000),
)

@Immutable
public data class TilasTokens(
    val ink: Color,
    val outlineStrong: Color,
    val hardShadow: Color,
    val highlight: Color,
    val paper: Color,
    val emerald: Color,
    val emeraldContainer: Color,
    val onEmeraldContainer: Color,
    val canvasGrid: Color,
    val cardSurface: Color,
    val borderThin: Dp = 2.dp,
    val borderThick: Dp = 2.5.dp,
    val shadowOffset: Dp = 4.dp,
    val shadowOffsetSmall: Dp = 3.dp,
)

public val TilasLightTokens: TilasTokens = TilasTokens(
    ink = Color(0xFF141B3D),
    outlineStrong = Color(0xFF141B3D),
    hardShadow = Color(0xFF141B3D),
    highlight = Color(0xFFFFD54A),
    paper = Color(0xFFFFFFFF),
    emerald = Color(0xFF0F8A5F),
    emeraldContainer = Color(0xFFC7F0DC),
    onEmeraldContainer = Color(0xFF003D27),
    canvasGrid = Color(0xFFECE3CF),
    cardSurface = Color(0xFFFFFFFF),
)

public val TilasDarkTokens: TilasTokens = TilasTokens(
    ink = Color(0xFFECEDF8),
    outlineStrong = Color(0xFFC9CDEB),
    hardShadow = Color(0xFF000000),
    highlight = Color(0xFF5A4500),
    paper = Color(0xFFF4F1EA),
    emerald = Color(0xFF7FDBB0),
    emeraldContainer = Color(0xFF0F4A35),
    onEmeraldContainer = Color(0xFFA9F0CF),
    canvasGrid = Color(0xFF22254A),
    cardSurface = Color(0xFF1E2140),
)

public val LocalTilasTokens: androidx.compose.runtime.ProvidableCompositionLocal<TilasTokens> =
    staticCompositionLocalOf { TilasLightTokens }
