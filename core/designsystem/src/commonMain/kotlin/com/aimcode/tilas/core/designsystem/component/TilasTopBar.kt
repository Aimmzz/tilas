package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.scaledMaxLines
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.app_name
import com.aimcode.tilas.core.i18n.common_back
import com.aimcode.tilas.core.i18n.common_save
import com.aimcode.tilas.core.i18n.nav_settings
import com.aimcode.tilas.core.i18n.settings_title
import org.jetbrains.compose.resources.stringResource

/**
 * Top bar Tilas: tinggi 60 dp, judul `titleLarge`. [showDivider] = garis bawah 2 dp (layar detail).
 * Sudah menangani inset status bar.
 */
@Composable
public fun TilasTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    showDivider: Boolean = false,
    subtitle: String? = null,
    onTitleClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val tokens = TilasTheme.tokens
    Column(modifier = modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(start = if (navigationIcon == null) 16.dp else 4.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            navigationIcon?.invoke()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(if (onTitleClick != null) Modifier.clickable(role = Role.Button, onClick = onTitleClick) else Modifier),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = tokens.ink,
                    maxLines = scaledMaxLines(),
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            actions()
        }
        if (showDivider) {
            HorizontalDivider(thickness = tokens.borderThin, color = tokens.outlineStrong)
        }
    }
}

/** Tombol ikon 48 dp dengan warna `ink`. [contentDescription] wajib dari strings. */
@Composable
public fun TilasIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(contentColor = TilasTheme.tokens.ink),
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(24.dp))
    }
}

@Preview
@Composable
private fun TilasTopBarLightPreview() = TilasPreview(dark = false, padded = false) { TopBarSample() }

@Preview
@Composable
private fun TilasTopBarDarkPreview() = TilasPreview(dark = true, padded = false) { TopBarSample() }

@Composable
private fun TopBarSample() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TilasTopBar(
            title = stringResource(Res.string.app_name),
            actions = {
                TilasIconButton(TilasIcons.Settings, stringResource(Res.string.nav_settings), {})
            },
        )
        TilasTopBar(
            title = stringResource(Res.string.settings_title),
            showDivider = true,
            navigationIcon = { TilasIconButton(TilasIcons.Back, stringResource(Res.string.common_back), {}) },
            actions = { TilasCompactButton(stringResource(Res.string.common_save), {}) },
        )
    }
}
