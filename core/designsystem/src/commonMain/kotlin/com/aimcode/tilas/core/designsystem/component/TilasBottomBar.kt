package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.nav_documents
import com.aimcode.tilas.core.i18n.nav_folders
import com.aimcode.tilas.core.i18n.nav_settings
import org.jetbrains.compose.resources.stringResource

@Immutable
public data class TilasBottomBarItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
)

/**
 * Bottom navigation: tinggi 80 dp, latar `surfaceContainer`, garis atas 2 dp,
 * indikator aktif pil 64×32 `primaryContainer`. Sudah menangani inset navigation bar.
 */
@Composable
public fun TilasBottomBar(
    items: List<TilasBottomBarItem>,
    modifier: Modifier = Modifier,
) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth().background(scheme.surfaceContainer)) {
        HorizontalDivider(thickness = tokens.borderThin, color = tokens.outlineStrong)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 78.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .selectable(selected = item.selected, role = Role.Tab, onClick = item.onClick)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 64.dp, height = 32.dp)
                            .clip(TilasShapeTokens.Pill)
                            .background(if (item.selected) scheme.primaryContainer else scheme.surfaceContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = if (item.selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (item.selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        ),
                        color = if (item.selected) tokens.ink else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun TilasBottomBarLightPreview() = TilasPreview(dark = false, padded = false) { BottomBarSample() }

@Preview
@Composable
private fun TilasBottomBarDarkPreview() = TilasPreview(dark = true, padded = false) { BottomBarSample() }

@Composable
private fun BottomBarSample() {
    TilasBottomBar(
        items = listOf(
            TilasBottomBarItem(stringResource(Res.string.nav_documents), TilasIcons.Document, true) {},
            TilasBottomBarItem(stringResource(Res.string.nav_folders), TilasIcons.Folder, false) {},
            TilasBottomBarItem(stringResource(Res.string.nav_settings), TilasIcons.Settings, false) {},
        ),
    )
}
