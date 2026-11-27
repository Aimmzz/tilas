package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.modifier.pressableHardShadow
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_cancel
import com.aimcode.tilas.core.i18n.common_save
import com.aimcode.tilas.core.i18n.common_scan
import org.jetbrains.compose.resources.stringResource

private const val DISABLED_ALPHA = 0.5f

/** Tombol utama saffron: garis 2,5 dp, radius 14, bayangan 4 dp, tinggi 56 dp. */
@Composable
public fun TilasPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val tokens = TilasTheme.tokens
    TilasButtonBase(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        container = MaterialTheme.colorScheme.secondary,
        content = MaterialTheme.colorScheme.onSecondary,
        shape = TilasShapeTokens.Button,
        border = tokens.borderThick,
        shadowOffset = tokens.shadowOffset,
        minHeight = 56.dp,
        iconSize = 22.dp,
    )
}

/** Tombol kedua: latar kartu, teks ink, garis 2,5 dp, tanpa bayangan, tinggi 56 dp. */
@Composable
public fun TilasSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val tokens = TilasTheme.tokens
    TilasButtonBase(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        container = tokens.cardSurface,
        content = tokens.ink,
        shape = TilasShapeTokens.Button,
        border = tokens.borderThick,
        shadowOffset = 0.dp,
        minHeight = 56.dp,
        iconSize = 22.dp,
    )
}

/** Tombol ringkas (mis. "Simpan" di top bar): latar primary, garis 2 dp, radius 12, bayangan 3 dp, tinggi 40 dp. */
@Composable
public fun TilasCompactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val tokens = TilasTheme.tokens
    TilasButtonBase(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        container = MaterialTheme.colorScheme.primary,
        content = MaterialTheme.colorScheme.onPrimary,
        shape = MaterialTheme.shapes.medium,
        border = tokens.borderThin,
        shadowOffset = tokens.shadowOffsetSmall,
        minHeight = 40.dp,
        iconSize = 20.dp,
        horizontalPadding = 14.dp,
    )
}

/** FAB extended saffron: garis 2,5 dp, radius 18, bayangan 4 dp, tinggi 60 dp, ikon 24 dp + label. */
@Composable
public fun TilasFab(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = TilasTheme.tokens
    TilasButtonBase(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = true,
        container = MaterialTheme.colorScheme.secondary,
        content = MaterialTheme.colorScheme.onSecondary,
        shape = TilasShapeTokens.Fab,
        border = tokens.borderThick,
        shadowOffset = tokens.shadowOffset,
        minHeight = 60.dp,
        iconSize = 24.dp,
        horizontalPadding = 20.dp,
    )
}

@Composable
private fun TilasButtonBase(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    icon: ImageVector?,
    enabled: Boolean,
    container: Color,
    content: Color,
    shape: Shape,
    border: Dp,
    shadowOffset: Dp,
    minHeight: Dp,
    iconSize: Dp,
    horizontalPadding: Dp = 20.dp,
) {
    val tokens = TilasTheme.tokens
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .pressableHardShadow(interaction, shape, tokens.hardShadow, if (enabled) shadowOffset else 0.dp)
            .heightIn(min = minHeight)
            .clip(shape)
            .background(container)
            .border(border, tokens.outlineStrong, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(PaddingValues(horizontal = horizontalPadding, vertical = 8.dp)),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = content, modifier = Modifier.size(iconSize))
        }
        Text(
            text = text,
            color = content,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview
@Composable
private fun TilasButtonsLightPreview() = TilasPreview(dark = false) { ButtonsSample() }

@Preview
@Composable
private fun TilasButtonsDarkPreview() = TilasPreview(dark = true) { ButtonsSample() }

@Composable
private fun ButtonsSample() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TilasPrimaryButton(stringResource(Res.string.common_save), {}, Modifier.fillMaxWidth(), icon = TilasIcons.Check)
        TilasSecondaryButton(stringResource(Res.string.common_cancel), {}, Modifier.fillMaxWidth())
        TilasCompactButton(stringResource(Res.string.common_save), {})
        TilasFab(stringResource(Res.string.common_scan), TilasIcons.Scan, {})
        TilasPrimaryButton(stringResource(Res.string.common_save), {}, enabled = false)
    }
}
