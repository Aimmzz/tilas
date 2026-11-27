package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aimcode.tilas.core.designsystem.modifier.hardShadow
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.singleLineAutoSize
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.scan_card_type_label
import com.aimcode.tilas.core.i18n.scan_importing
import com.aimcode.tilas.core.i18n.scan_mode_document
import com.aimcode.tilas.core.i18n.scan_mode_document_desc
import com.aimcode.tilas.core.i18n.scan_mode_document_tag
import com.aimcode.tilas.core.i18n.scan_mode_image
import com.aimcode.tilas.core.i18n.scan_mode_image_desc
import com.aimcode.tilas.core.i18n.scan_mode_image_tag
import org.jetbrains.compose.resources.stringResource

/** Warna kotak label di kiri [TilasOptionCard]. */
public enum class OptionTagTone { Primary, Emerald, Tertiary }

/**
 * Kartu pilihan tunggal: kotak label 48 dp, judul + keterangan, titik radio di kanan.
 * Terpilih: latar kartu + bayangan keras; tidak terpilih: latar layar tanpa bayangan.
 */
@Composable
public fun TilasOptionCard(
    tag: String,
    tone: OptionTagTone,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = TilasTheme.tokens
    val shape = MaterialTheme.shapes.large
    val (tagContainer, tagContent) = tone.colors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = tokens.shadowOffsetSmall, bottom = tokens.shadowOffsetSmall)
            .then(if (selected) Modifier.hardShadow(shape, tokens.hardShadow, tokens.shadowOffsetSmall) else Modifier)
            .clip(shape)
            .background(if (selected) tokens.cardSurface else MaterialTheme.colorScheme.background)
            .border(tokens.borderThin, tokens.outlineStrong, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(tagContainer)
                .border(tokens.borderThin, tokens.outlineStrong, MaterialTheme.shapes.medium),
            contentAlignment = Alignment.Center,
        ) {
            // Kotak tag berukuran tetap: huruf besar diperkecil seperlunya supaya "PDF"/"JPG" tetap utuh.
            Text(
                tag,
                style = MaterialTheme.typography.labelLarge,
                color = tagContent,
                maxLines = 1,
                autoSize = singleLineAutoSize(MaterialTheme.typography.labelLarge.fontSize),
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = tokens.ink)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        RadioDot(selected)
    }
}

@Composable
private fun OptionTagTone.colors(): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    val tokens = TilasTheme.tokens
    return when (this) {
        OptionTagTone.Primary -> scheme.primaryContainer to scheme.onPrimaryContainer
        OptionTagTone.Emerald -> tokens.emerald to tokens.paper
        OptionTagTone.Tertiary -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    }
}

/** Panel bergaris dengan label huruf kapital kecil di atas isi (mis. pilihan jenis kartu). Latar `tertiaryContainer`. */
@Composable
public fun TilasLabeledPanel(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = TilasTheme.tokens
    val shape = MaterialTheme.shapes.large
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .border(tokens.borderThin, tokens.outlineStrong, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        content()
    }
}

/** Dialog progres yang tidak bisa ditutup pengguna (dipakai selama proses singkat seperti menyimpan hasil scan). */
@Composable
public fun TilasProgressDialog(message: String) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        ProgressCard(message)
    }
}

@Composable
private fun ProgressCard(message: String) {
    TilasCard(modifier = Modifier.fillMaxWidth().padding(end = 4.dp, bottom = 4.dp)) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = TilasTheme.tokens.borderThick,
            )
            Text(message, style = MaterialTheme.typography.bodyLarge, color = TilasTheme.tokens.ink)
        }
    }
}

@Preview
@Composable
private fun TilasOptionCardLightPreview() = TilasPreview(dark = false) { OptionSample() }

@Preview
@Composable
private fun TilasOptionCardDarkPreview() = TilasPreview(dark = true) { OptionSample() }

@Composable
private fun OptionSample() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TilasOptionCard(
            tag = stringResource(Res.string.scan_mode_document_tag),
            tone = OptionTagTone.Primary,
            title = stringResource(Res.string.scan_mode_document),
            description = stringResource(Res.string.scan_mode_document_desc),
            selected = true,
            onClick = {},
        )
        TilasOptionCard(
            tag = stringResource(Res.string.scan_mode_image_tag),
            tone = OptionTagTone.Emerald,
            title = stringResource(Res.string.scan_mode_image),
            description = stringResource(Res.string.scan_mode_image_desc),
            selected = false,
            onClick = {},
        )
        TilasLabeledPanel(label = stringResource(Res.string.scan_card_type_label)) {}
        ProgressCard(stringResource(Res.string.scan_importing))
    }
}
