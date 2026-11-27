package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.modifier.hardShadow
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.LARGE_FONT_SCALE
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.scaledMaxLines
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.export_estimate
import com.aimcode.tilas.core.i18n.export_quality_medium
import com.aimcode.tilas.core.i18n.export_quality_small
import com.aimcode.tilas.core.i18n.export_watermark_label
import com.aimcode.tilas.core.i18n.export_watermark_off_hint
import com.aimcode.tilas.core.i18n.export_watermark_opacity
import org.jetbrains.compose.resources.stringResource

/**
 * Pilihan radio berbentuk kartu bergaris (mis. "Ukuran file"), dengan teks tambahan di kanan.
 * Terpilih: latar `primaryContainer` + bayangan keras kecil.
 */
@Composable
public fun TilasRadioCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
) {
    val tokens = TilasTheme.tokens
    val shape = MaterialTheme.shapes.medium
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = tokens.shadowOffsetSmall, bottom = tokens.shadowOffsetSmall)
            .then(if (selected) Modifier.hardShadow(shape, tokens.hardShadow, tokens.shadowOffsetSmall) else Modifier)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else tokens.cardSurface)
            .border(tokens.borderThin, tokens.outlineStrong, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioDot(selected)
        // Huruf besar: keterangan kanan pindah ke bawah label supaya label tidak terpatah di tengah kata.
        val stacked = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
        if (stacked) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall, color = tokens.ink)
                if (trailingText != null) {
                    Text(trailingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Text(label, style = MaterialTheme.typography.titleSmall, color = tokens.ink, modifier = Modifier.weight(1f))
            if (trailingText != null) {
                Text(trailingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * Kartu bergaris dengan judul, keterangan, dan [TilasSwitch]. Isi [content] hanya tampil saat menyala
 * (mis. pengaturan watermark). Seluruh baris judul bisa diketuk.
 */
@Composable
public fun TilasToggleCard(
    title: String,
    supportingText: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val tokens = TilasTheme.tokens
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tokens.cardSurface)
            .border(tokens.borderThin, tokens.outlineStrong, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = tokens.ink)
                Text(
                    supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = scaledMaxLines(),
                    overflow = TextOverflow.Ellipsis,
                )
            }
            // Baris sudah toggleable; switch hanya tampilan supaya tidak ada dua target sentuh.
            TilasSwitch(checked = checked, onCheckedChange = null)
        }
        if (checked) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
        }
    }
}

/** Slider bertema Tilas: jalur & jempol `primary`, jalur sisa `outlineVariant`. */
@Composable
public fun TilasSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    contentDescription: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        modifier = modifier
            .fillMaxWidth()
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        colors = SliderDefaults.colors(
            thumbColor = scheme.primary,
            activeTrackColor = scheme.primary,
            inactiveTrackColor = scheme.outlineVariant,
            activeTickColor = scheme.onPrimary,
            inactiveTickColor = scheme.primary,
        ),
    )
}

/** Garis putus-putus pemisah bagian (mis. di atas baris "Folder" pada sheet export). */
@Composable
public fun TilasDashedDivider(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.outlineVariant
    val width = TilasTheme.tokens.borderThin
    Row(
        modifier
            .fillMaxWidth()
            .height(width)
            .drawBehind {
                val stroke = size.height
                drawLine(
                    color = color,
                    start = Offset(0f, stroke / 2),
                    end = Offset(size.width, stroke / 2),
                    strokeWidth = stroke,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH.toPx(), GAP.toPx())),
                )
            },
    ) {}
}

/** Tautan teks `primary` dengan target sentuh pill (mis. "Format lain: PNG"). */
@Composable
public fun TilasTextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .clip(TilasShapeTokens.Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 40.dp)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    )
}

private val DASH = 6.dp
private val GAP = 4.dp

@Preview
@Composable
private fun FormComponentsLightPreview() = TilasPreview(dark = false) { FormSample() }

@Preview
@Composable
private fun FormComponentsDarkPreview() = TilasPreview(dark = true) { FormSample() }

@Composable
private fun FormSample() {
    var selected by remember { mutableStateOf(1) }
    var watermark by remember { mutableStateOf(true) }
    var opacity by remember { mutableFloatStateOf(0.25f) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TilasRadioCard(
            label = stringResource(Res.string.export_quality_small),
            selected = selected == 0,
            onClick = { selected = 0 },
            trailingText = stringResource(Res.string.export_estimate, "420 KB"),
        )
        TilasRadioCard(
            label = stringResource(Res.string.export_quality_medium),
            selected = selected == 1,
            onClick = { selected = 1 },
            trailingText = stringResource(Res.string.export_estimate, "1,2 MB"),
        )
        TilasToggleCard(
            title = stringResource(Res.string.export_watermark_label),
            supportingText = stringResource(Res.string.export_watermark_off_hint),
            checked = watermark,
            onCheckedChange = { watermark = it },
        ) {
            Text(stringResource(Res.string.export_watermark_opacity), style = MaterialTheme.typography.labelLarge)
            TilasSlider(opacity, { opacity = it }, 0.1f..0.6f)
        }
        TilasDashedDivider()
    }
}
