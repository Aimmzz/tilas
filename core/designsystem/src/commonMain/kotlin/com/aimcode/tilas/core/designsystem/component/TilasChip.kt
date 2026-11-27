package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.colors
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.nav_documents
import com.aimcode.tilas.core.i18n.nav_folders
import com.aimcode.tilas.core.model.FolderColor
import org.jetbrains.compose.resources.stringResource

/**
 * Chip pil, tinggi 36 dp, garis 2 dp. Terpilih: primary/onPrimary.
 * Dengan [folderColor]: pasangan warna folder (terpilih tetap primary).
 */
@Composable
public fun TilasChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    folderColor: FolderColor? = null,
    leadingIcon: ImageVector? = null,
) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when {
        selected -> scheme.primary to scheme.onPrimary
        folderColor != null -> folderColor.colors().let { it.container to it.content }
        else -> tokens.cardSurface to tokens.ink
    }
    val shape = TilasShapeTokens.Pill
    Row(
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(shape)
            .background(container)
            .border(tokens.borderThin, tokens.outlineStrong, shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
        }
        Text(
            text = label,
            color = content,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview
@Composable
private fun TilasChipLightPreview() = TilasPreview(dark = false) { ChipSample() }

@Preview
@Composable
private fun TilasChipDarkPreview() = TilasPreview(dark = true) { ChipSample() }

@Composable
private fun ChipSample() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState()),
    ) {
        TilasChip(stringResource(Res.string.nav_documents), selected = true, onClick = {})
        FolderColor.entries.forEach { color ->
            TilasChip(stringResource(Res.string.nav_folders), selected = false, onClick = {}, folderColor = color)
        }
        TilasChip(stringResource(Res.string.nav_folders), selected = false, onClick = {}, leadingIcon = TilasIcons.Folder)
    }
}
