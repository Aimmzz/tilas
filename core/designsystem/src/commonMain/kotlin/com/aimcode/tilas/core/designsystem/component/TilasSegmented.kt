package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.singleLineAutoSize
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.settings_theme_dark
import com.aimcode.tilas.core.i18n.settings_theme_light
import com.aimcode.tilas.core.i18n.settings_theme_system
import org.jetbrains.compose.resources.stringResource

/**
 * Segmented control: kontainer garis 2 dp radius 12, tinggi 44 dp.
 * Terpilih: latar `ink` (terang) / `primary` (gelap) dengan teks kontras.
 */
@Composable
public fun TilasSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    val dark = TilasTheme.isDark
    val selectedContainer = if (dark) scheme.primary else tokens.ink
    val selectedContent = if (dark) scheme.onPrimary else tokens.cardSurface
    val shape = MaterialTheme.shapes.medium
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(tokens.cardSurface)
            .border(tokens.borderThin, tokens.outlineStrong, shape)
            .selectableGroup(),
    ) {
        options.forEachIndexed { index, label ->
            if (index > 0) {
                Box(Modifier.width(tokens.borderThin).fillMaxHeight().background(tokens.outlineStrong))
            }
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (selected) selectedContainer else tokens.cardSurface)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(index) })
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (selected) selectedContent else tokens.ink,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    // Kata tidak dipatahkan di tengah: huruf besar diperkecil seperlunya agar muat satu baris.
                    maxLines = 1,
                    autoSize = singleLineAutoSize(MaterialTheme.typography.labelLarge.fontSize),
                )
            }
        }
    }
}

@Preview
@Composable
private fun TilasSegmentedLightPreview() = TilasPreview(dark = false) { SegmentedSample() }

@Preview
@Composable
private fun TilasSegmentedDarkPreview() = TilasPreview(dark = true) { SegmentedSample() }

@Composable
private fun SegmentedSample() {
    TilasSegmented(
        options = listOf(
            stringResource(Res.string.settings_theme_system),
            stringResource(Res.string.settings_theme_light),
            stringResource(Res.string.settings_theme_dark),
        ),
        selectedIndex = 0,
        onSelect = {},
    )
}
