package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.aimcode.tilas.core.designsystem.modifier.hardShadow
import com.aimcode.tilas.core.designsystem.modifier.pressableHardShadow
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.settings_tagline
import org.jetbrains.compose.resources.stringResource

/**
 * Kartu Tilas: latar `cardSurface`, garis 2 dp, radius 16, bayangan keras 4 dp, padding 12 dp.
 * Parent perlu ruang 4 dp di kanan/bawah untuk bayangan.
 */
@Composable
public fun TilasCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = TilasTheme.tokens
    val shape = MaterialTheme.shapes.large
    val interaction = remember { MutableInteractionSource() }
    val shadow = if (onClick != null) {
        Modifier.pressableHardShadow(interaction, shape, tokens.hardShadow, tokens.shadowOffset)
    } else {
        Modifier.hardShadow(shape, tokens.hardShadow, tokens.shadowOffset)
    }
    Column(
        modifier = modifier
            .then(shadow)
            .clip(shape)
            .background(tokens.cardSurface)
            .border(tokens.borderThin, tokens.outlineStrong, shape)
            .then(
                if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                else Modifier,
            )
            .padding(contentPadding),
        content = content,
    )
}

@Preview
@Composable
private fun TilasCardLightPreview() = TilasPreview(dark = false) { CardSample() }

@Preview
@Composable
private fun TilasCardDarkPreview() = TilasPreview(dark = true) { CardSample() }

@Composable
private fun CardSample() {
    TilasCard(onClick = {}) {
        Text(stringResource(Res.string.settings_tagline), style = MaterialTheme.typography.titleMedium)
    }
}
