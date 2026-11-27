package com.aimcode.tilas.core.designsystem.theme

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Batas baris untuk teks yang normalnya dipotong jadi [lines] baris. Kalau huruf diperbesar (font scale ≥
 * [LARGE_FONT_SCALE]), satu baris tambahan diizinkan supaya teks tidak terpotong (SPEC §14, font scale 200%).
 */
@Composable
@ReadOnlyComposable
public fun scaledMaxLines(lines: Int = 1): Int =
    if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) lines + 1 else lines

/** Mulai dari sini huruf dianggap "besar". */
public const val LARGE_FONT_SCALE: Float = 1.5f

/**
 * Label pendek satu baris di ruang sempit (segmen, alat editor): kalau huruf diperbesar dan tidak muat, ukuran
 * diturunkan bertahap sampai muat, bukan dipotong atau dipatah di tengah kata.
 */
internal fun singleLineAutoSize(maxFontSize: TextUnit): TextAutoSize =
    TextAutoSize.StepBased(minFontSize = AUTO_SIZE_MIN_FONT, maxFontSize = maxFontSize)

private val AUTO_SIZE_MIN_FONT = 9.sp
