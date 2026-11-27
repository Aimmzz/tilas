package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.colors
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.app_name
import com.aimcode.tilas.core.i18n.doc_action_delete
import com.aimcode.tilas.core.i18n.doc_action_move
import com.aimcode.tilas.core.i18n.doc_action_rename
import com.aimcode.tilas.core.i18n.labelRes
import com.aimcode.tilas.core.model.FolderColor
import org.jetbrains.compose.resources.stringResource

/**
 * Baris aksi di bottom sheet opsi (ikon + label, tinggi min 52 dp).
 * [destructive] memakai warna `error` untuk aksi seperti Hapus.
 */
@Composable
public fun TilasActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    val color = if (destructive) MaterialTheme.colorScheme.error else TilasTheme.tokens.ink
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, color = color)
    }
}

/** Pill kecil berwarna folder di kartu dokumen. */
@Composable
public fun FolderPill(name: String, color: FolderColor, modifier: Modifier = Modifier) {
    val colors = color.colors()
    Text(
        text = name,
        style = MaterialTheme.typography.labelSmall,
        color = colors.content,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(TilasShapeTokens.Pill)
            .background(colors.container)
            .padding(horizontal = 10.dp, vertical = 1.dp),
    )
}

/** Kotak warna folder (dipakai di daftar folder). */
@Composable
public fun FolderSwatch(color: FolderColor, modifier: Modifier = Modifier) {
    val colors = color.colors()
    val shape = MaterialTheme.shapes.small
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(shape)
            .background(colors.container)
            .border(TilasTheme.tokens.borderThin, TilasTheme.tokens.outlineStrong, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(TilasIcons.Folder, contentDescription = null, tint = colors.content, modifier = Modifier.size(22.dp))
    }
}

/** Pilihan warna folder: lingkaran 44 dp, yang terpilih diberi tanda centang. */
@Composable
public fun FolderColorPicker(
    selected: FolderColor,
    onSelect: (FolderColor) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = TilasTheme.tokens
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FolderColor.entries.forEach { color ->
            val colors = color.colors()
            val label = stringResource(color.labelRes)
            val isSelected = color == selected
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(color) })
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.container)
                        .border(
                            if (isSelected) tokens.borderThick else tokens.borderThin,
                            tokens.outlineStrong,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(TilasIcons.Check, contentDescription = null, tint = colors.content, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

/** Logo Tilas: kotak "T" primary + nama app (header Beranda). */
@Composable
public fun TilasLogo(modifier: Modifier = Modifier) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    val name = stringResource(Res.string.app_name)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val shape = MaterialTheme.shapes.small
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(shape)
                .background(scheme.primary)
                .border(tokens.borderThin, tokens.outlineStrong, shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(name.take(1), style = MaterialTheme.typography.titleLarge, color = scheme.onPrimary)
        }
        Text(name, style = MaterialTheme.typography.titleLarge, color = tokens.ink)
    }
}

@Preview
@Composable
private fun TilasActionsLightPreview() = TilasPreview(dark = false) { ActionsSample() }

@Preview
@Composable
private fun TilasActionsDarkPreview() = TilasPreview(dark = true) { ActionsSample() }

@Composable
private fun ActionsSample() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TilasLogo()
        TilasActionRow(TilasIcons.Edit, stringResource(Res.string.doc_action_rename), onClick = {})
        TilasActionRow(TilasIcons.FolderMove, stringResource(Res.string.doc_action_move), onClick = {})
        TilasActionRow(TilasIcons.Trash, stringResource(Res.string.doc_action_delete), onClick = {}, destructive = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FolderColor.entries.forEach { FolderPill(stringResource(it.labelRes), it) }
        }
        FolderSwatch(FolderColor.EMERALD)
        FolderColorPicker(selected = FolderColor.TERTIARY, onSelect = {})
    }
}
