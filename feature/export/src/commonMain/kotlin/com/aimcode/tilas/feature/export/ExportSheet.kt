package com.aimcode.tilas.feature.export

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.common.FileSizeFormatter
import com.aimcode.tilas.core.designsystem.component.FolderPill
import com.aimcode.tilas.core.designsystem.component.HandNote
import com.aimcode.tilas.core.designsystem.component.SectionLabel
import com.aimcode.tilas.core.designsystem.component.TilasBottomSheet
import com.aimcode.tilas.core.designsystem.component.TilasChip
import com.aimcode.tilas.core.designsystem.component.TilasDashedDivider
import com.aimcode.tilas.core.designsystem.component.TilasDialog
import com.aimcode.tilas.core.designsystem.component.TilasPrimaryButton
import com.aimcode.tilas.core.designsystem.component.TilasProgressDialog
import com.aimcode.tilas.core.designsystem.component.TilasRadioCard
import com.aimcode.tilas.core.designsystem.component.TilasRadioRow
import com.aimcode.tilas.core.designsystem.component.TilasSecondaryButton
import com.aimcode.tilas.core.designsystem.component.TilasSegmented
import com.aimcode.tilas.core.designsystem.component.TilasSlider
import com.aimcode.tilas.core.designsystem.component.TilasTextField
import com.aimcode.tilas.core.designsystem.component.TilasTextLink
import com.aimcode.tilas.core.designsystem.component.TilasToggleCard
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.card_layout_label
import com.aimcode.tilas.core.i18n.card_layout_side_by_side
import com.aimcode.tilas.core.i18n.card_layout_stacked
import com.aimcode.tilas.core.i18n.common_cancel
import com.aimcode.tilas.core.i18n.common_save
import com.aimcode.tilas.core.i18n.export_ad_free_note
import com.aimcode.tilas.core.i18n.export_estimate
import com.aimcode.tilas.core.i18n.export_estimating
import com.aimcode.tilas.core.i18n.export_file_name_empty
import com.aimcode.tilas.core.i18n.export_file_name_label
import com.aimcode.tilas.core.i18n.export_folder_label
import com.aimcode.tilas.core.i18n.export_folder_title
import com.aimcode.tilas.core.i18n.export_format_jpg
import com.aimcode.tilas.core.i18n.export_format_label
import com.aimcode.tilas.core.i18n.export_format_pdf
import com.aimcode.tilas.core.i18n.export_format_png
import com.aimcode.tilas.core.i18n.export_format_png_short
import com.aimcode.tilas.core.i18n.export_paper_a4
import com.aimcode.tilas.core.i18n.export_paper_f4
import com.aimcode.tilas.core.i18n.export_paper_fit
import com.aimcode.tilas.core.i18n.export_paper_label
import com.aimcode.tilas.core.i18n.export_paper_letter
import com.aimcode.tilas.core.i18n.export_quality_label
import com.aimcode.tilas.core.i18n.export_quality_medium
import com.aimcode.tilas.core.i18n.export_quality_original
import com.aimcode.tilas.core.i18n.export_quality_small
import com.aimcode.tilas.core.i18n.export_share
import com.aimcode.tilas.core.i18n.export_title
import com.aimcode.tilas.core.i18n.export_watermark_label
import com.aimcode.tilas.core.i18n.export_watermark_off_hint
import com.aimcode.tilas.core.i18n.export_watermark_on_hint
import com.aimcode.tilas.core.i18n.export_watermark_opacity
import com.aimcode.tilas.core.i18n.export_watermark_opacity_value
import com.aimcode.tilas.core.i18n.export_watermark_style_center
import com.aimcode.tilas.core.i18n.export_watermark_style_tiled
import com.aimcode.tilas.core.i18n.export_watermark_text_empty
import com.aimcode.tilas.core.i18n.export_watermark_text_placeholder
import com.aimcode.tilas.core.i18n.export_working
import com.aimcode.tilas.core.i18n.folder_none
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.ExportFormat
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkStyle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Sheet export, pemilih folder, dan dialog progres. Stateless: semua lewat [onAction]. */
@Composable
fun ExportScreen(state: ExportUiState, onAction: (ExportAction) -> Unit) {
    if (state.visible) {
        TilasBottomSheet(
            onDismissRequest = { onAction(ExportAction.Dismiss) },
            title = stringResource(Res.string.export_title),
        ) {
            ExportSheetContent(state, onAction)
        }
    }
    if (state.visible && state.folderPickerVisible) FolderPickerDialog(state, onAction)
    if (state.working) TilasProgressDialog(stringResource(Res.string.export_working))
}

@Composable
internal fun ExportSheetContent(state: ExportUiState, onAction: (ExportAction) -> Unit) {
    val separator = if (Locale.current.language == "id") ',' else '.'
    Column(
        modifier = Modifier.fillMaxWidth().weightlessScroll(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HandNote(stringResource(Res.string.export_ad_free_note), tilted = true)
        FileNameField(state, onAction)
        FormatSection(state, onAction)
        val cardLayout = state.cardLayout
        if (cardLayout != null) {
            CardLayoutSection(cardLayout, onAction)
        } else if (state.format == ExportFormat.PDF) {
            PaperSection(state, onAction)
        }
        QualitySection(state, onAction, separator)
        WatermarkSection(state, onAction)
        TilasDashedDivider()
        FolderRow(state, onAction)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TilasSecondaryButton(
            text = stringResource(Res.string.export_share),
            onClick = { onAction(ExportAction.Share) },
            icon = TilasIcons.Share,
            enabled = state.canSubmit,
            modifier = Modifier.weight(1f),
        )
        TilasPrimaryButton(
            text = stringResource(Res.string.common_save),
            onClick = { onAction(ExportAction.Save) },
            icon = TilasIcons.Download,
            enabled = state.canSubmit,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Isi sheet bisa lebih tinggi dari layar; tombol di bawahnya tetap terlihat. */
@Composable
private fun Modifier.weightlessScroll(): Modifier =
    heightIn(max = SCROLL_MAX_HEIGHT).verticalScroll(rememberScrollState())

@Composable
private fun FileNameField(state: ExportUiState, onAction: (ExportAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(stringResource(Res.string.export_file_name_label))
        TilasTextField(
            value = state.fileName,
            onValueChange = { onAction(ExportAction.FileNameChange(it)) },
            modifier = Modifier.fillMaxWidth(),
        )
        if (!state.fileNameValid) ErrorText(stringResource(Res.string.export_file_name_empty))
    }
}

@Composable
private fun FormatSection(state: ExportUiState, onAction: (ExportAction) -> Unit) {
    // PNG disembunyikan di balik tautan supaya pilihan utama tetap dua (SPEC §7.5).
    val formats = if (state.format == ExportFormat.PNG) ExportFormat.entries else listOf(ExportFormat.PDF, ExportFormat.JPG)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(stringResource(Res.string.export_format_label))
        TilasSegmented(
            options = formats.map { stringResource(it.label()) },
            selectedIndex = formats.indexOf(state.format),
            onSelect = { onAction(ExportAction.SelectFormat(formats[it])) },
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.format != ExportFormat.PNG) {
            TilasTextLink(
                text = stringResource(Res.string.export_format_png),
                onClick = { onAction(ExportAction.SelectFormat(ExportFormat.PNG)) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaperSection(state: ExportUiState, onAction: (ExportAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(stringResource(Res.string.export_paper_label))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PaperSize.entries.forEach { paper ->
                TilasChip(
                    label = stringResource(paper.label()),
                    selected = state.paper == paper,
                    onClick = { onAction(ExportAction.SelectPaper(paper)) },
                )
            }
        }
    }
}

/** Kartu: selalu satu lembar A4 ukuran asli, jadi yang dipilih hanya tata letaknya (SPEC §7.6). */
@Composable
private fun CardLayoutSection(layout: CardLayout, onAction: (ExportAction) -> Unit) {
    val layouts = CardLayout.entries
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(stringResource(Res.string.card_layout_label))
        TilasSegmented(
            options = layouts.map { stringResource(it.label()) },
            selectedIndex = layouts.indexOf(layout),
            onSelect = { onAction(ExportAction.SelectCardLayout(layouts[it])) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun QualitySection(state: ExportUiState, onAction: (ExportAction) -> Unit, separator: Char) {
    val estimating = stringResource(Res.string.export_estimating)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(stringResource(Res.string.export_quality_label))
        Quality.entries.forEach { quality ->
            val bytes = state.estimates[quality]
            TilasRadioCard(
                label = stringResource(quality.label()),
                selected = state.quality == quality,
                onClick = { onAction(ExportAction.SelectQuality(quality)) },
                trailingText = when {
                    bytes != null -> stringResource(Res.string.export_estimate, FileSizeFormatter.format(bytes, separator))
                    state.estimating -> estimating
                    else -> null
                },
            )
        }
    }
}

@Composable
private fun WatermarkSection(state: ExportUiState, onAction: (ExportAction) -> Unit) {
    val hint = if (state.watermarkEnabled && state.watermarkText.isNotBlank()) {
        stringResource(Res.string.export_watermark_on_hint, state.watermarkText.trim())
    } else {
        stringResource(Res.string.export_watermark_off_hint)
    }
    TilasToggleCard(
        title = stringResource(Res.string.export_watermark_label),
        supportingText = hint,
        checked = state.watermarkEnabled,
        onCheckedChange = { onAction(ExportAction.SetWatermarkEnabled(it)) },
    ) {
        TilasTextField(
            value = state.watermarkText,
            onValueChange = { onAction(ExportAction.WatermarkTextChange(it)) },
            placeholder = stringResource(Res.string.export_watermark_text_placeholder),
            modifier = Modifier.fillMaxWidth(),
        )
        if (!state.watermarkValid) ErrorText(stringResource(Res.string.export_watermark_text_empty))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(Res.string.export_watermark_opacity),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(Res.string.export_watermark_opacity_value, (state.watermarkOpacity * 100).roundToInt()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        TilasSlider(
            value = state.watermarkOpacity,
            onValueChange = { onAction(ExportAction.WatermarkOpacityChange(it)) },
            valueRange = UserSettings.MIN_WATERMARK_OPACITY..UserSettings.MAX_WATERMARK_OPACITY,
            contentDescription = stringResource(Res.string.export_watermark_opacity),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WatermarkStyle.entries.forEach { style ->
                TilasChip(
                    label = stringResource(style.label()),
                    selected = state.watermarkStyle == style,
                    onClick = { onAction(ExportAction.SelectWatermarkStyle(style)) },
                )
            }
        }
    }
}

@Composable
private fun FolderRow(state: ExportUiState, onAction: (ExportAction) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { onAction(ExportAction.OpenFolderPicker) }
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionLabel(stringResource(Res.string.export_folder_label), Modifier.weight(1f))
        val folder = state.folder
        if (folder != null) {
            FolderPill(folder.name, folder.color)
        } else {
            Text(
                stringResource(Res.string.folder_none),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun FolderPickerDialog(state: ExportUiState, onAction: (ExportAction) -> Unit) {
    TilasDialog(
        title = stringResource(Res.string.export_folder_title),
        onDismissRequest = { onAction(ExportAction.DismissFolderPicker) },
        dismissText = stringResource(Res.string.common_cancel),
    ) {
        Column(Modifier.heightIn(max = FOLDER_LIST_MAX_HEIGHT).verticalScroll(rememberScrollState())) {
            TilasRadioRow(
                label = stringResource(Res.string.folder_none),
                selected = state.folderId == null,
                onClick = { onAction(ExportAction.SelectFolder(null)) },
            )
            state.folders.forEach { folder ->
                TilasRadioRow(
                    label = folder.name,
                    selected = state.folderId == folder.id,
                    onClick = { onAction(ExportAction.SelectFolder(folder.id)) },
                )
            }
        }
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}

private fun ExportFormat.label(): StringResource = when (this) {
    ExportFormat.PDF -> Res.string.export_format_pdf
    ExportFormat.JPG -> Res.string.export_format_jpg
    ExportFormat.PNG -> Res.string.export_format_png_short
}

private fun PaperSize.label(): StringResource = when (this) {
    PaperSize.A4 -> Res.string.export_paper_a4
    PaperSize.F4 -> Res.string.export_paper_f4
    PaperSize.LETTER -> Res.string.export_paper_letter
    PaperSize.FIT_IMAGE -> Res.string.export_paper_fit
}

private fun CardLayout.label(): StringResource = when (this) {
    CardLayout.STACKED -> Res.string.card_layout_stacked
    CardLayout.SIDE_BY_SIDE -> Res.string.card_layout_side_by_side
}

private fun Quality.label(): StringResource = when (this) {
    Quality.SMALL -> Res.string.export_quality_small
    Quality.MEDIUM -> Res.string.export_quality_medium
    Quality.ORIGINAL -> Res.string.export_quality_original
}

private fun WatermarkStyle.label(): StringResource = when (this) {
    WatermarkStyle.DIAGONAL_CENTER -> Res.string.export_watermark_style_center
    WatermarkStyle.TILED -> Res.string.export_watermark_style_tiled
}

private val SCROLL_MAX_HEIGHT = 520.dp
private val FOLDER_LIST_MAX_HEIGHT = 360.dp

private val previewState = ExportUiState(
    visible = true,
    documentId = "doc",
    fileName = "KTP Budi",
    estimates = mapOf(Quality.SMALL to 420_000L, Quality.MEDIUM to 1_240_000L, Quality.ORIGINAL to 3_960_000L),
    watermarkEnabled = true,
    watermarkText = "Hanya untuk pendaftaran CPNS 2026",
    folderId = "f1",
    folders = listOf(
        com.aimcode.tilas.core.model.Folder(
            id = "f1",
            name = "Pribadi",
            color = FolderColor.entries.first(),
            createdAt = kotlin.time.Instant.fromEpochMilliseconds(0),
            documentCount = 3,
        ),
    ),
)

@Preview
@Composable
private fun ExportSheetLightPreview() = TilasPreview(dark = false) { Column { ExportSheetContent(previewState) {} } }

@Preview
@Composable
private fun ExportSheetDarkPreview() = TilasPreview(dark = true) {
    Column {
        ExportSheetContent(previewState.copy(watermarkEnabled = false, format = ExportFormat.PNG, cardLayout = CardLayout.STACKED)) {}
    }
}
