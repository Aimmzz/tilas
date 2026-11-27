package com.aimcode.tilas.shared.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection

/** Padding scaffold (bottom bar) + inset status bar di atas, untuk layar top-level tanpa top bar. */
@Composable
internal fun PaddingValues.withStatusBar(): PaddingValues {
    val direction = LocalLayoutDirection.current
    val status = WindowInsets.statusBars.asPaddingValues()
    return PaddingValues(
        start = calculateStartPadding(direction),
        end = calculateEndPadding(direction),
        top = calculateTopPadding() + status.calculateTopPadding(),
        bottom = calculateBottomPadding(),
    )
}
