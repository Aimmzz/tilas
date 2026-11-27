package com.aimcode.tilas.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.aimcode.tilas.core.model.FolderColor

@Immutable
public data class ContainerColors(val container: Color, val content: Color)

/** Pasangan latar/teks untuk chip & pill folder (DESIGN §2.2). */
@Composable
@ReadOnlyComposable
public fun FolderColor.colors(): ContainerColors {
    val scheme = MaterialTheme.colorScheme
    val tokens = LocalTilasTokens.current
    return when (this) {
        FolderColor.PRIMARY -> ContainerColors(scheme.primaryContainer, scheme.onPrimaryContainer)
        FolderColor.SECONDARY -> ContainerColors(scheme.secondaryContainer, scheme.onSecondaryContainer)
        FolderColor.TERTIARY -> ContainerColors(scheme.tertiaryContainer, scheme.onTertiaryContainer)
        FolderColor.EMERALD -> ContainerColors(tokens.emeraldContainer, tokens.onEmeraldContainer)
    }
}
