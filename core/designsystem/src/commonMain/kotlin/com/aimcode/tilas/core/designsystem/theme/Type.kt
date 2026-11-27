package com.aimcode.tilas.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.aimcode.tilas.core.designsystem.Res
import com.aimcode.tilas.core.designsystem.bricolage_grotesque_bold
import com.aimcode.tilas.core.designsystem.bricolage_grotesque_extrabold
import com.aimcode.tilas.core.designsystem.bricolage_grotesque_semibold
import com.aimcode.tilas.core.designsystem.caveat_bold
import com.aimcode.tilas.core.designsystem.plus_jakarta_sans_bold
import com.aimcode.tilas.core.designsystem.plus_jakarta_sans_extrabold
import com.aimcode.tilas.core.designsystem.plus_jakarta_sans_medium
import com.aimcode.tilas.core.designsystem.plus_jakarta_sans_regular
import com.aimcode.tilas.core.designsystem.plus_jakarta_sans_semibold
import org.jetbrains.compose.resources.Font

// Skala tipografi dari DESIGN.md §3.

@Composable
internal fun bricolageGrotesque(): FontFamily = FontFamily(
    Font(Res.font.bricolage_grotesque_semibold, FontWeight.SemiBold),
    Font(Res.font.bricolage_grotesque_bold, FontWeight.Bold),
    Font(Res.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold),
)

@Composable
internal fun plusJakartaSans(): FontFamily = FontFamily(
    Font(Res.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(Res.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(Res.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(Res.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(Res.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

@Composable
internal fun caveat(): FontFamily = FontFamily(Font(Res.font.caveat_bold, FontWeight.Bold))

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit = 0.sp,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
)

@Composable
internal fun tilasTypography(): Typography {
    val display = bricolageGrotesque()
    val body = plusJakartaSans()
    return Typography(
        displaySmall = style(display, FontWeight.ExtraBold, 36.sp, 40.sp, (-0.5).sp),
        headlineLarge = style(display, FontWeight.ExtraBold, 34.sp, 38.sp, (-0.8).sp),
        headlineMedium = style(display, FontWeight.ExtraBold, 28.sp, 32.sp, (-0.5).sp),
        headlineSmall = style(display, FontWeight.ExtraBold, 24.sp, 30.sp, (-0.3).sp),
        titleLarge = style(display, FontWeight.ExtraBold, 22.sp, 28.sp, (-0.3).sp),
        titleMedium = style(body, FontWeight.Bold, 16.sp, 22.sp),
        titleSmall = style(body, FontWeight.Bold, 14.sp, 20.sp),
        bodyLarge = style(body, FontWeight.Normal, 16.sp, 24.sp),
        bodyMedium = style(body, FontWeight.Normal, 14.sp, 20.sp),
        bodySmall = style(body, FontWeight.Medium, 12.sp, 16.sp),
        labelLarge = style(body, FontWeight.ExtraBold, 15.sp, 20.sp),
        labelMedium = style(body, FontWeight.Bold, 13.sp, 16.sp),
        // Dipakai untuk judul seksi; teks di-uppercase oleh komponen SectionLabel.
        labelSmall = style(body, FontWeight.ExtraBold, 11.sp, 14.sp, 0.8.sp),
    )
}

/** Gaya ekstra di luar Material 3. */
@Immutable
public data class TilasExtraTypography(
    val handNote: TextStyle,
)

@Composable
internal fun tilasExtraTypography(): TilasExtraTypography = TilasExtraTypography(
    handNote = style(caveat(), FontWeight.Bold, 20.sp, 24.sp),
)

public val LocalTilasExtraTypography: androidx.compose.runtime.ProvidableCompositionLocal<TilasExtraTypography> =
    staticCompositionLocalOf { TilasExtraTypography(handNote = TextStyle.Default) }
