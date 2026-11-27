package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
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
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.language_name_english
import com.aimcode.tilas.core.i18n.language_name_indonesian
import com.aimcode.tilas.core.i18n.licenses_font_license
import com.aimcode.tilas.core.i18n.licenses_font_names
import com.aimcode.tilas.core.i18n.paper_a4
import com.aimcode.tilas.core.i18n.settings_default_paper
import com.aimcode.tilas.core.i18n.settings_dynamic_color
import com.aimcode.tilas.core.i18n.settings_dynamic_color_off
import com.aimcode.tilas.core.i18n.settings_language_english_sub
import com.aimcode.tilas.core.i18n.settings_language_indonesian_sub
import com.aimcode.tilas.core.i18n.settings_section_language
import org.jetbrains.compose.resources.stringResource

private val RowMinHeight = 48.dp

/** Judul seksi kecil: `labelSmall`, UPPERCASE, warna `onSurfaceVariant` (mis. "TEMA", "FORMAT"). */
@Composable
public fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/** Pemisah tipis antar-baris di dalam kartu. */
@Composable
public fun TilasRowDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

/** Baris pilihan radio (judul + keterangan opsional). Seluruh baris bisa diketuk. */
@Composable
public fun TilasRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioDot(selected)
        RowTexts(label, supportingText, Modifier.weight(1f))
    }
}

/** Baris setelan dengan nilai di kanan (warna `primary`). */
@Composable
public fun TilasValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Label dan nilai masing-masing paling lebar setengah baris: nilai panjang (contoh nama file) turun baris
        // di kanan, tidak mendesak label (font scale 200%).
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            color = TilasTheme.tokens.ink,
            modifier = Modifier.weight(1f, fill = false),
        )
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false).padding(start = 12.dp),
        )
    }
}

/** Baris teks (judul + keterangan opsional), bisa diketuk kalau [onClick] ada (mis. daftar lisensi). */
@Composable
public fun TilasTextRow(
    label: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowTexts(label, supportingText, Modifier.weight(1f))
    }
}

/** Baris setelan dengan [TilasSwitch]. Seluruh baris toggleable (target sentuh besar). */
@Composable
public fun TilasSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = RowMinHeight)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowTexts(label, supportingText, Modifier.weight(1f))
        TilasSwitch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun RowTexts(label: String, supportingText: String?, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = TilasTheme.tokens.ink)
        if (supportingText != null) {
            Text(supportingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun RadioDot(selected: Boolean) {
    val tokens = TilasTheme.tokens
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(tokens.cardSurface)
            .border(tokens.borderThin, tokens.outlineStrong, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
    }
}

@Preview
@Composable
private fun TilasListRowsLightPreview() = TilasPreview(dark = false) { RowsSample() }

@Preview
@Composable
private fun TilasListRowsDarkPreview() = TilasPreview(dark = true) { RowsSample() }

@Composable
private fun RowsSample() {
    TilasCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
        SectionLabel(stringResource(Res.string.settings_section_language), Modifier.padding(top = 6.dp, bottom = 2.dp))
        TilasRadioRow(
            stringResource(Res.string.language_name_indonesian),
            selected = true,
            onClick = {},
            supportingText = stringResource(Res.string.settings_language_indonesian_sub),
        )
        TilasRowDivider()
        TilasRadioRow(
            stringResource(Res.string.language_name_english),
            selected = false,
            onClick = {},
            supportingText = stringResource(Res.string.settings_language_english_sub),
        )
        TilasRowDivider()
        TilasValueRow(stringResource(Res.string.settings_default_paper), stringResource(Res.string.paper_a4), onClick = {})
        TilasRowDivider()
        TilasTextRow(
            stringResource(Res.string.licenses_font_names),
            supportingText = stringResource(Res.string.licenses_font_license),
            onClick = {},
        )
        TilasRowDivider()
        TilasSwitchRow(
            stringResource(Res.string.settings_dynamic_color),
            checked = false,
            onCheckedChange = {},
            supportingText = stringResource(Res.string.settings_dynamic_color_off),
        )
    }
}
