package com.aimcode.tilas.feature.scan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.OptionTagTone
import com.aimcode.tilas.core.designsystem.component.TilasBottomSheet
import com.aimcode.tilas.core.designsystem.component.TilasChip
import com.aimcode.tilas.core.designsystem.component.TilasDialog
import com.aimcode.tilas.core.designsystem.component.TilasLabeledPanel
import com.aimcode.tilas.core.designsystem.component.TilasOptionCard
import com.aimcode.tilas.core.designsystem.component.TilasPrimaryButton
import com.aimcode.tilas.core.designsystem.component.TilasProgressDialog
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.card_type_debit_credit
import com.aimcode.tilas.core.i18n.card_type_ktp
import com.aimcode.tilas.core.i18n.card_type_npwp
import com.aimcode.tilas.core.i18n.card_type_other
import com.aimcode.tilas.core.i18n.card_type_sim
import com.aimcode.tilas.core.i18n.common_cancel
import com.aimcode.tilas.core.i18n.common_close
import com.aimcode.tilas.core.i18n.common_ok
import com.aimcode.tilas.core.i18n.scan_card_type_label
import com.aimcode.tilas.core.i18n.scan_import_failed
import com.aimcode.tilas.core.i18n.scan_importing
import com.aimcode.tilas.core.i18n.scan_mode_card
import com.aimcode.tilas.core.i18n.scan_mode_card_desc
import com.aimcode.tilas.core.i18n.scan_mode_card_tag
import com.aimcode.tilas.core.i18n.scan_mode_document
import com.aimcode.tilas.core.i18n.scan_mode_document_desc
import com.aimcode.tilas.core.i18n.scan_mode_document_tag
import com.aimcode.tilas.core.i18n.scan_mode_image
import com.aimcode.tilas.core.i18n.scan_mode_image_desc
import com.aimcode.tilas.core.i18n.scan_mode_image_tag
import com.aimcode.tilas.core.i18n.scan_pick_gallery
import com.aimcode.tilas.core.i18n.scan_sheet_title
import com.aimcode.tilas.core.i18n.scan_start
import com.aimcode.tilas.core.i18n.scan_storage_full_message
import com.aimcode.tilas.core.i18n.scan_storage_full_title
import com.aimcode.tilas.core.i18n.scan_unavailable_message
import com.aimcode.tilas.core.i18n.scan_unavailable_title
import com.aimcode.tilas.core.i18n.common_error_generic
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.DocumentType
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Sheet pilih mode, dialog gagal, dan progres impor. Stateless. */
@Composable
fun ScanScreen(state: ScanUiState, onAction: (ScanAction) -> Unit) {
    if (state.sheetVisible) {
        TilasBottomSheet(
            onDismissRequest = { onAction(ScanAction.DismissSheet) },
            title = stringResource(Res.string.scan_sheet_title),
            titleAction = stringResource(Res.string.common_cancel),
        ) {
            ScanModeContent(state, onAction)
        }
    }
    if (state.isImporting) TilasProgressDialog(stringResource(Res.string.scan_importing))
    ScanDialogs(state.dialog, onAction)
}

private data class ModeOption(
    val mode: DocumentType,
    val tag: StringResource,
    val tone: OptionTagTone,
    val title: StringResource,
    val description: StringResource,
)

private val modeOptions = listOf(
    ModeOption(DocumentType.DOCUMENT, Res.string.scan_mode_document_tag, OptionTagTone.Primary, Res.string.scan_mode_document, Res.string.scan_mode_document_desc),
    ModeOption(DocumentType.IMAGE, Res.string.scan_mode_image_tag, OptionTagTone.Emerald, Res.string.scan_mode_image, Res.string.scan_mode_image_desc),
    ModeOption(DocumentType.CARD, Res.string.scan_mode_card_tag, OptionTagTone.Tertiary, Res.string.scan_mode_card, Res.string.scan_mode_card_desc),
)

internal val CardType.labelRes: StringResource
    get() = when (this) {
        CardType.KTP -> Res.string.card_type_ktp
        CardType.SIM -> Res.string.card_type_sim
        CardType.DEBIT_CREDIT -> Res.string.card_type_debit_credit
        CardType.NPWP -> Res.string.card_type_npwp
        CardType.OTHER -> Res.string.card_type_other
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScanModeContent(state: ScanUiState, onAction: (ScanAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        modeOptions.forEach { option ->
            TilasOptionCard(
                tag = stringResource(option.tag),
                tone = option.tone,
                title = stringResource(option.title),
                description = stringResource(option.description),
                selected = state.mode == option.mode,
                onClick = { onAction(ScanAction.SelectMode(option.mode)) },
            )
        }
        if (state.mode == DocumentType.CARD) {
            TilasLabeledPanel(label = stringResource(Res.string.scan_card_type_label)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardType.entries.forEach { type ->
                        TilasChip(
                            label = stringResource(type.labelRes),
                            selected = state.cardType == type,
                            onClick = { onAction(ScanAction.SelectCardType(type)) },
                        )
                    }
                }
            }
        }
        TilasPrimaryButton(
            text = stringResource(Res.string.scan_start),
            icon = TilasIcons.Scan,
            onClick = { onAction(ScanAction.StartScan) },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
    }
}

@Composable
private fun ScanDialogs(dialog: ScanDialog?, onAction: (ScanAction) -> Unit) {
    val dismiss = { onAction(ScanAction.DismissDialog) }
    when (dialog) {
        null -> Unit
        ScanDialog.ScannerUnavailable -> TilasDialog(
            title = stringResource(Res.string.scan_unavailable_title),
            onDismissRequest = dismiss,
            dismissText = stringResource(Res.string.common_close),
            confirmText = stringResource(Res.string.scan_pick_gallery),
            onConfirm = { onAction(ScanAction.PickFromGallery) },
        ) {
            DialogText(stringResource(Res.string.scan_unavailable_message))
        }
        ScanDialog.StorageFull -> TilasDialog(
            title = stringResource(Res.string.scan_storage_full_title),
            onDismissRequest = dismiss,
            dismissText = stringResource(Res.string.common_ok),
        ) {
            DialogText(stringResource(Res.string.scan_storage_full_message))
        }
        ScanDialog.ImportFailed -> TilasDialog(
            title = stringResource(Res.string.common_error_generic),
            onDismissRequest = dismiss,
            dismissText = stringResource(Res.string.common_ok),
        ) {
            DialogText(stringResource(Res.string.scan_import_failed))
        }
    }
}

@Composable
private fun DialogText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// Preview isi sheet tanpa ModalBottomSheet (dialog tidak bisa dirender di preview).
@Preview
@Composable
private fun ScanModeLightPreview() = TilasPreview(dark = false) {
    ScanModeContent(ScanUiState(mode = DocumentType.DOCUMENT), onAction = {})
}

@Preview
@Composable
private fun ScanModeCardDarkPreview() = TilasPreview(dark = true) {
    ScanModeContent(ScanUiState(mode = DocumentType.CARD, cardType = CardType.SIM), onAction = {})
}
