package com.aimcode.tilas.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.model.ThemeMode

/** Pembungkus `@Preview`: tema Tilas terang/gelap + latar `background`. */
@Composable
public fun TilasPreview(
    dark: Boolean,
    padded: Boolean = true,
    content: @Composable () -> Unit,
) {
    TilasTheme(themeMode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .then(if (padded) Modifier.padding(16.dp) else Modifier),
        ) {
            content()
        }
    }
}
