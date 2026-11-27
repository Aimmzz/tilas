package com.aimcode.tilas.feature.scan.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.aimcode.tilas.core.common.card.CardSheetLayout
import com.aimcode.tilas.core.designsystem.component.CROP_OVERLAY_INSET
import com.aimcode.tilas.core.designsystem.component.CardCropOverlay
import com.aimcode.tilas.core.designsystem.component.CardSideState
import com.aimcode.tilas.core.designsystem.component.CardSideStatus
import com.aimcode.tilas.core.designsystem.component.HandNote
import com.aimcode.tilas.core.designsystem.component.PagePreview
import com.aimcode.tilas.core.designsystem.component.PaperSheetPreview
import com.aimcode.tilas.core.designsystem.component.SectionLabel
import com.aimcode.tilas.core.designsystem.component.SheetImage
import com.aimcode.tilas.core.designsystem.component.TilasActionRow
import com.aimcode.tilas.core.designsystem.component.TilasBottomSheet
import com.aimcode.tilas.core.designsystem.component.TilasIconButton
import com.aimcode.tilas.core.designsystem.component.TilasNotice
import com.aimcode.tilas.core.designsystem.component.TilasPrimaryButton
import com.aimcode.tilas.core.designsystem.component.TilasProgressDialog
import com.aimcode.tilas.core.designsystem.component.TilasSecondaryButton
import com.aimcode.tilas.core.designsystem.component.TilasSegmented
import com.aimcode.tilas.core.designsystem.component.TilasTopBar
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.card_add_back
import com.aimcode.tilas.core.i18n.card_auto_cropped_note
import com.aimcode.tilas.core.i18n.card_continue_save
import com.aimcode.tilas.core.i18n.card_crop_frame
import com.aimcode.tilas.core.i18n.card_crop_hint
import com.aimcode.tilas.core.i18n.card_crop_needed_hint
import com.aimcode.tilas.core.i18n.card_crop_rotate
import com.aimcode.tilas.core.i18n.card_crop_title
import com.aimcode.tilas.core.i18n.card_cvv_tip
import com.aimcode.tilas.core.i18n.card_layout_label
import com.aimcode.tilas.core.i18n.card_layout_side_by_side
import com.aimcode.tilas.core.i18n.card_layout_stacked
import com.aimcode.tilas.core.i18n.card_privacy_note
import com.aimcode.tilas.core.i18n.card_redo_side
import com.aimcode.tilas.core.i18n.card_redo_title
import com.aimcode.tilas.core.i18n.card_result_title
import com.aimcode.tilas.core.i18n.card_sheet_caption
import com.aimcode.tilas.core.i18n.card_side_adjust_crop
import com.aimcode.tilas.core.i18n.card_side_back
import com.aimcode.tilas.core.i18n.card_side_front
import com.aimcode.tilas.core.i18n.card_side_rescan
import com.aimcode.tilas.core.i18n.card_status_done
import com.aimcode.tilas.core.i18n.card_status_needs_crop
import com.aimcode.tilas.core.i18n.card_status_skipped
import com.aimcode.tilas.core.i18n.common_back
import com.aimcode.tilas.core.i18n.editor_crop_apply
import com.aimcode.tilas.core.i18n.editor_crop_handle
import com.aimcode.tilas.core.i18n.editor_processing
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CardResultScreen(state: CardResultUiState, onAction: (CardResultAction) -> Unit) {
    // Back sistem saat crop manual terbuka membatalkan crop, bukan menutup layar.
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.crop != null,
        onBackCompleted = { onAction(CardResultAction.CancelCrop) },
    )
    val crop = state.crop
    if (crop != null) {
        CardCropContent(crop, enabled = !state.isBusy, onAction = onAction)
    } else {
        CardResultContent(state, onAction)
    }
    CardResultSheets(state, onAction)
    if (state.isBusy) TilasProgressDialog(stringResource(Res.string.editor_processing))
}

@Composable
private fun CardResultContent(state: CardResultUiState, onAction: (CardResultAction) -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TilasTopBar(
            title = stringResource(Res.string.card_result_title),
            subtitle = state.title.takeIf { it.isNotEmpty() },
            showDivider = true,
            navigationIcon = {
                TilasIconButton(TilasIcons.Back, stringResource(Res.string.common_back), { onAction(CardResultAction.Back) })
            },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SideTile(state.front, index = 0, label = Res.string.card_side_front, onAction = onAction, modifier = Modifier.weight(1f))
                SideTile(state.back, index = 1, label = Res.string.card_side_back, onAction = onAction, modifier = Modifier.weight(1f))
            }
            PaperSheetPreview(
                paperAspect = CardSheetLayout.PAGE_WIDTH_PT / CardSheetLayout.PAGE_HEIGHT_PT,
                images = sheetImages(state),
                caption = stringResource(Res.string.card_sheet_caption),
            )
            if (state.allCropped) {
                HandNote(
                    stringResource(Res.string.card_auto_cropped_note),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            SectionLabel(stringResource(Res.string.card_layout_label))
            val layouts = CardLayout.entries
            TilasSegmented(
                options = layouts.map { stringResource(it.label()) },
                selectedIndex = layouts.indexOf(state.layout),
                onSelect = { onAction(CardResultAction.SelectLayout(layouts[it])) },
                modifier = Modifier.fillMaxWidth(),
            )
            TilasNotice(stringResource(Res.string.card_privacy_note), TilasIcons.Lock)
            if (state.showCvvTip) TilasNotice(stringResource(Res.string.card_cvv_tip), TilasIcons.Info, emphasized = false)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TilasSecondaryButton(
                text = stringResource(Res.string.card_redo_side),
                onClick = { onAction(CardResultAction.StartRedo) },
                enabled = state.sides.isNotEmpty() && !state.isBusy,
                modifier = Modifier.weight(1f),
            )
            TilasPrimaryButton(
                text = stringResource(Res.string.card_continue_save),
                onClick = { onAction(CardResultAction.Continue) },
                enabled = state.canContinue,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SideTile(page: Page?, index: Int, label: StringResource, onAction: (CardResultAction) -> Unit, modifier: Modifier) {
    val sideState = when {
        page == null -> CardSideState.Missing
        page.crop == null -> CardSideState.NeedsCrop
        else -> CardSideState.Done
    }
    val status = when (sideState) {
        CardSideState.Done -> Res.string.card_status_done
        CardSideState.NeedsCrop -> Res.string.card_status_needs_crop
        CardSideState.Missing -> Res.string.card_status_skipped
    }
    CardSideStatus(
        label = stringResource(label),
        state = sideState,
        statusText = stringResource(status),
        onClick = { onAction(CardResultAction.TapSide(index)) },
        modifier = modifier,
    )
}

@Composable
private fun sheetImages(state: CardResultUiState): List<SheetImage> {
    val rects = CardSheetLayout.place(state.layout, state.sides.map { it.isVerticalCard() })
    val labels = listOf(stringResource(Res.string.card_side_front), stringResource(Res.string.card_side_back))
    return state.sides.zip(rects).mapIndexed { index, (page, rect) ->
        SheetImage(
            imagePath = page.processedPath,
            left = rect.left / CardSheetLayout.PAGE_WIDTH_PT,
            top = rect.top / CardSheetLayout.PAGE_HEIGHT_PT,
            width = rect.width / CardSheetLayout.PAGE_WIDTH_PT,
            height = rect.height / CardSheetLayout.PAGE_HEIGHT_PT,
            contentDescription = labels[index],
            cacheKey = "${page.filter}|${page.rotation}|${page.crop}",
        )
    }
}

/** Orientasi sisi di lembar: dari bingkai crop kalau ada, kalau belum dari gambar asli. */
private fun Page.isVerticalCard(): Boolean =
    crop?.let { CardFrameGeometry.isVertical(CardFrameGeometry.fromQuad(it), widthPx, heightPx) } ?: (heightPx > widthPx)

@Composable
private fun CardCropContent(crop: CardCropState, enabled: Boolean, onAction: (CardResultAction) -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TilasTopBar(
            title = stringResource(Res.string.card_crop_title),
            subtitle = stringResource(if (crop.sideIndex == 0) Res.string.card_side_front else Res.string.card_side_back),
            showDivider = true,
            navigationIcon = {
                TilasIconButton(TilasIcons.Back, stringResource(Res.string.common_back), { onAction(CardResultAction.CancelCrop) })
            },
        )
        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            Box {
                PagePreview(
                    imagePath = crop.imagePath,
                    aspectRatio = crop.imageWidth.toFloat() / crop.imageHeight,
                    contentDescription = null,
                    modifier = Modifier.padding(CROP_OVERLAY_INSET),
                )
                val handles = (1..CORNERS).map { stringResource(Res.string.editor_crop_handle, it) }
                CardCropOverlay(
                    frame = Rect(crop.frame.left, crop.frame.top, crop.frame.right, crop.frame.bottom),
                    onMove = { dx, dy -> if (enabled) onAction(CardResultAction.MoveFrame(dx, dy)) },
                    onResize = { corner, dx, dy -> if (enabled) onAction(CardResultAction.ResizeFrame(corner, dx, dy)) },
                    handleDescription = { handles[it] },
                    frameDescription = stringResource(Res.string.card_crop_frame),
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(if (crop.required) Res.string.card_crop_needed_hint else Res.string.card_crop_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TilasSecondaryButton(
                    text = stringResource(Res.string.card_crop_rotate),
                    onClick = { onAction(CardResultAction.RotateFrame) },
                    icon = TilasIcons.Rotate,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                )
                TilasPrimaryButton(
                    text = stringResource(Res.string.editor_crop_apply),
                    onClick = { onAction(CardResultAction.ApplyCrop) },
                    icon = TilasIcons.Check,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CardResultSheets(state: CardResultUiState, onAction: (CardResultAction) -> Unit) {
    val sideLabels = listOf(Res.string.card_side_front, Res.string.card_side_back)
    when (val sheet = state.sheet) {
        CardResultSheet.RedoSide -> TilasBottomSheet(
            onDismissRequest = { onAction(CardResultAction.DismissSheet) },
            title = stringResource(Res.string.card_redo_title),
        ) {
            state.sides.indices.forEach { index ->
                TilasActionRow(TilasIcons.Rescan, stringResource(sideLabels[index]), { onAction(CardResultAction.RescanSide(index)) })
            }
        }
        is CardResultSheet.SideOptions -> TilasBottomSheet(
            onDismissRequest = { onAction(CardResultAction.DismissSheet) },
            title = stringResource(sideLabels[sheet.index]),
        ) {
            TilasActionRow(TilasIcons.Crop, stringResource(Res.string.card_side_adjust_crop), { onAction(CardResultAction.AdjustCrop(sheet.index)) })
            TilasActionRow(TilasIcons.Rescan, stringResource(Res.string.card_side_rescan), { onAction(CardResultAction.RescanSide(sheet.index)) })
            if (sheet.index == 0 && state.back == null) {
                TilasActionRow(TilasIcons.Plus, stringResource(Res.string.card_add_back), { onAction(CardResultAction.TapSide(1)) })
            }
        }
        null -> Unit
    }
}

private fun CardLayout.label(): StringResource = when (this) {
    CardLayout.STACKED -> Res.string.card_layout_stacked
    CardLayout.SIDE_BY_SIDE -> Res.string.card_layout_side_by_side
}

private const val CORNERS = 4

private fun previewPage(index: Int, cropped: Boolean) = Page(
    id = "p$index",
    documentId = "d1",
    index = index,
    originalPath = "",
    processedPath = "",
    thumbPath = "",
    filter = PageFilter.ORIGINAL,
    rotation = 0,
    crop = if (cropped) CardFrameGeometry.toQuad(CardFrame(0f, 0f, 1f, 1f)) else null,
    widthPx = 1012,
    heightPx = 638,
)

private val previewState = CardResultUiState(
    isLoading = false,
    documentId = "d1",
    title = "KTP 26 Nov 2026 16.33",
    cardType = CardType.DEBIT_CREDIT,
    sides = listOf(previewPage(0, cropped = true), previewPage(1, cropped = false)),
)

@Preview
@Composable
private fun CardResultLightPreview() = TilasPreview(dark = false, padded = false) { CardResultContent(previewState, onAction = {}) }

@Preview
@Composable
private fun CardResultDarkPreview() = TilasPreview(dark = true, padded = false) {
    CardResultContent(previewState.copy(sides = listOf(previewPage(0, cropped = true)), layout = CardLayout.SIDE_BY_SIDE), onAction = {})
}

@Preview
@Composable
private fun CardCropLightPreview() = TilasPreview(dark = false, padded = false) {
    CardCropContent(
        CardCropState("p1", 1, "", 1600, 1200, CardFrame(0.1f, 0.15f, 0.8f, 0.67f), vertical = false, required = true),
        enabled = true,
        onAction = {},
    )
}

@Preview
@Composable
private fun CardCropDarkPreview() = TilasPreview(dark = true, padded = false) {
    CardCropContent(
        CardCropState("p1", 0, "", 1600, 1200, CardFrame(0.1f, 0.15f, 0.8f, 0.67f), vertical = false, required = false),
        enabled = true,
        onAction = {},
    )
}
