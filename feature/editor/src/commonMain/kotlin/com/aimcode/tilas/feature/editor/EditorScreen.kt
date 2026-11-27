package com.aimcode.tilas.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.aimcode.tilas.core.designsystem.component.FilterSwatchStyle
import com.aimcode.tilas.core.designsystem.component.PageIndicatorPill
import com.aimcode.tilas.core.designsystem.component.PagePreview
import com.aimcode.tilas.core.designsystem.component.TilasCompactButton
import com.aimcode.tilas.core.designsystem.component.TilasDialog
import com.aimcode.tilas.core.designsystem.component.TilasFilterSwatch
import com.aimcode.tilas.core.designsystem.component.TilasIconButton
import com.aimcode.tilas.core.designsystem.component.TilasProgressDialog
import com.aimcode.tilas.core.designsystem.component.TilasTextField
import com.aimcode.tilas.core.designsystem.component.TilasToolButton
import com.aimcode.tilas.core.designsystem.component.TilasTopBar
import com.aimcode.tilas.core.designsystem.component.canvasGrid
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_back
import com.aimcode.tilas.core.i18n.common_cancel
import com.aimcode.tilas.core.i18n.common_delete
import com.aimcode.tilas.core.i18n.common_save
import com.aimcode.tilas.core.i18n.doc_rename_hint
import com.aimcode.tilas.core.i18n.doc_rename_title
import com.aimcode.tilas.core.i18n.editor_delete_last_message
import com.aimcode.tilas.core.i18n.editor_delete_message
import com.aimcode.tilas.core.i18n.editor_delete_title
import com.aimcode.tilas.core.i18n.editor_filter_apply_all
import com.aimcode.tilas.core.i18n.editor_filter_black_white
import com.aimcode.tilas.core.i18n.editor_filter_grayscale
import com.aimcode.tilas.core.i18n.editor_filter_original
import com.aimcode.tilas.core.i18n.editor_filter_sharp
import com.aimcode.tilas.core.i18n.editor_page_indicator
import com.aimcode.tilas.core.i18n.editor_processing
import com.aimcode.tilas.core.i18n.editor_processing_progress
import com.aimcode.tilas.core.i18n.editor_title_hint
import com.aimcode.tilas.core.i18n.editor_tool_crop
import com.aimcode.tilas.core.i18n.editor_tool_delete
import com.aimcode.tilas.core.i18n.editor_tool_filter
import com.aimcode.tilas.core.i18n.editor_tool_rescan
import com.aimcode.tilas.core.i18n.editor_tool_rotate
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun EditorScreen(state: EditorUiState, onAction: (EditorAction) -> Unit, modifier: Modifier = Modifier) {
    val tokens = TilasTheme.tokens
    // Back sistem (termasuk gesture dari tepi layar) di mode crop membatalkan crop, bukan menutup editor.
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.mode == EditorMode.Crop,
        onBackCompleted = { onAction(EditorAction.CancelCrop) },
    )
    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TilasTopBar(
            title = state.title,
            subtitle = stringResource(Res.string.editor_title_hint),
            onTitleClick = { onAction(EditorAction.StartRename) },
            showDivider = true,
            navigationIcon = {
                TilasIconButton(TilasIcons.Back, stringResource(Res.string.common_back), { onAction(EditorAction.Back) })
            },
            actions = {
                TilasCompactButton(
                    text = stringResource(Res.string.common_save),
                    onClick = { onAction(EditorAction.Export) },
                    icon = TilasIcons.Download,
                    enabled = state.canExport,
                )
            },
        )
        val page = state.currentPage
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .canvasGrid(tokens.canvasGrid),
        ) {
            val cropDraft = state.cropDraft
            if (state.mode == EditorMode.Crop && page != null && cropDraft != null) {
                CropEditor(page, cropDraft, enabled = !state.isBusy, onAction = onAction, modifier = Modifier.fillMaxSize())
            } else if (state.pages.isNotEmpty()) {
                PagePager(state, onAction)
            }
        }
        EditorToolbar(state, onAction)
        if (state.mode == EditorMode.Filter && page != null) FilterStrip(page.filter, !state.isBusy, onAction)
        PageStrip(
            pages = state.pages,
            currentIndex = state.currentIndex,
            enabled = !state.isBusy && state.mode == EditorMode.Filter,
            onSelect = { onAction(EditorAction.SelectPage(it)) },
            onReorder = { onAction(EditorAction.Reorder(it)) },
            onAddPage = { onAction(EditorAction.AddPages) },
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
        )
    }
    EditorOverlays(state, onAction)
}

@Composable
private fun PagePager(state: EditorUiState, onAction: (EditorAction) -> Unit) {
    val pagerState = rememberPagerState(initialPage = state.currentIndex) { state.pages.size }
    val latestIndex by rememberUpdatedState(state.currentIndex)
    val reducedMotion = TilasTheme.reducedMotion
    LaunchedEffect(state.currentIndex) {
        if (pagerState.currentPage != state.currentIndex) {
            if (reducedMotion) pagerState.scrollToPage(state.currentIndex) else pagerState.animateScrollToPage(state.currentIndex)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { settled ->
            if (settled != latestIndex) onAction(EditorAction.SelectPage(settled))
        }
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            key = { state.pages[it].id },
            userScrollEnabled = !state.isBusy,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { index ->
            val page = state.pages[index]
            Box(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 16.dp), contentAlignment = Alignment.Center) {
                PagePreview(
                    imagePath = page.processedPath,
                    aspectRatio = CropGeometry.processedAspect(page, lockCard = state.documentType == DocumentType.CARD),
                    contentDescription = stringResource(Res.string.editor_page_indicator, index + 1, state.pages.size),
                    cacheKey = page.cacheKey(),
                )
            }
        }
        PageIndicatorPill(
            text = stringResource(Res.string.editor_page_indicator, state.currentIndex + 1, state.pages.size),
            modifier = Modifier.padding(bottom = 10.dp),
        )
    }
}

@Composable
private fun EditorToolbar(state: EditorUiState, onAction: (EditorAction) -> Unit) {
    val tokens = TilasTheme.tokens
    val enabled = !state.isBusy && state.currentPage != null
    Column(Modifier.background(tokens.cardSurface)) {
        HorizontalDivider(thickness = tokens.borderThin, color = tokens.outlineStrong)
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TilasToolButton(
                icon = TilasIcons.Crop,
                label = stringResource(Res.string.editor_tool_crop),
                onClick = { onAction(EditorAction.SelectMode(EditorMode.Crop)) },
                selected = state.mode == EditorMode.Crop,
                enabled = enabled,
                modifier = Modifier.weight(1f),
            )
            TilasToolButton(
                icon = TilasIcons.Rotate,
                label = stringResource(Res.string.editor_tool_rotate),
                onClick = { onAction(EditorAction.Rotate) },
                enabled = enabled && state.mode == EditorMode.Filter,
                modifier = Modifier.weight(1f),
            )
            TilasToolButton(
                icon = TilasIcons.Filter,
                label = stringResource(Res.string.editor_tool_filter),
                onClick = { onAction(EditorAction.SelectMode(EditorMode.Filter)) },
                selected = state.mode == EditorMode.Filter,
                enabled = enabled,
                modifier = Modifier.weight(1f),
            )
            TilasToolButton(
                icon = TilasIcons.Rescan,
                label = stringResource(Res.string.editor_tool_rescan),
                onClick = { onAction(EditorAction.Rescan) },
                enabled = enabled && state.mode == EditorMode.Filter,
                modifier = Modifier.weight(1f),
            )
            TilasToolButton(
                icon = TilasIcons.Trash,
                label = stringResource(Res.string.editor_tool_delete),
                onClick = { onAction(EditorAction.StartDelete) },
                destructive = true,
                enabled = enabled && state.mode == EditorMode.Filter,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private data class FilterOption(val filter: PageFilter, val style: FilterSwatchStyle, val label: StringResource)

private val filterOptions = listOf(
    FilterOption(PageFilter.ORIGINAL, FilterSwatchStyle.Original, Res.string.editor_filter_original),
    FilterOption(PageFilter.GRAYSCALE, FilterSwatchStyle.Grayscale, Res.string.editor_filter_grayscale),
    FilterOption(PageFilter.BLACK_WHITE, FilterSwatchStyle.BlackWhite, Res.string.editor_filter_black_white),
    FilterOption(PageFilter.SHARP, FilterSwatchStyle.Sharp, Res.string.editor_filter_sharp),
)

@Composable
private fun FilterStrip(selected: PageFilter, enabled: Boolean, onAction: (EditorAction) -> Unit) {
    Column(Modifier.background(TilasTheme.tokens.cardSurface).padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            filterOptions.forEach { option ->
                TilasFilterSwatch(
                    style = option.style,
                    label = stringResource(option.label),
                    selected = option.filter == selected,
                    onClick = { if (enabled) onAction(EditorAction.SetFilter(option.filter)) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text(
            text = stringResource(Res.string.editor_filter_apply_all),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 4.dp)
                .clickable(enabled = enabled, role = Role.Button) { onAction(EditorAction.ApplyFilterToAll) }
                .padding(horizontal = 4.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun EditorOverlays(state: EditorUiState, onAction: (EditorAction) -> Unit) {
    when (val progress = state.progress) {
        null -> Unit
        EditorProgress.SinglePage -> TilasProgressDialog(stringResource(Res.string.editor_processing))
        is EditorProgress.Pages -> TilasProgressDialog(
            stringResource(Res.string.editor_processing_progress, (progress.done + 1).coerceAtMost(progress.total), progress.total),
        )
    }
    val dismiss = { onAction(EditorAction.DismissDialog) }
    when (val dialog = state.dialog) {
        null -> Unit
        is EditorDialog.Rename -> TilasDialog(
            title = stringResource(Res.string.doc_rename_title),
            onDismissRequest = dismiss,
            dismissText = stringResource(Res.string.common_cancel),
            confirmText = stringResource(Res.string.common_save),
            onConfirm = { onAction(EditorAction.ConfirmDialog) },
            confirmEnabled = dialog.text.isNotBlank(),
        ) {
            TilasTextField(
                value = dialog.text,
                onValueChange = { onAction(EditorAction.RenameTextChange(it)) },
                placeholder = stringResource(Res.string.doc_rename_hint),
            )
        }
        is EditorDialog.DeletePage -> TilasDialog(
            title = stringResource(Res.string.editor_delete_title),
            onDismissRequest = dismiss,
            dismissText = stringResource(Res.string.common_cancel),
            confirmText = stringResource(Res.string.common_delete),
            onConfirm = { onAction(EditorAction.ConfirmDialog) },
        ) {
            Text(
                text = if (dialog.isLastPage) {
                    stringResource(Res.string.editor_delete_last_message)
                } else {
                    stringResource(Res.string.editor_delete_message, dialog.pageNumber)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val previewState = EditorUiState(
    isLoading = false,
    documentId = "d1",
    title = "Scan 26 Nov 2026 16.33",
    documentType = DocumentType.DOCUMENT,
    pages = List(3) { index ->
        Page(
            id = "p$index",
            documentId = "d1",
            index = index,
            originalPath = "",
            processedPath = "",
            thumbPath = "",
            filter = if (index == 1) PageFilter.SHARP else PageFilter.ORIGINAL,
            rotation = 0,
            crop = null,
            widthPx = 2480,
            heightPx = 3508,
        )
    },
    currentIndex = 1,
)

@Preview
@Composable
private fun EditorLightPreview() = TilasPreview(dark = false, padded = false) { EditorScreen(previewState, onAction = {}) }

@Preview
@Composable
private fun EditorDarkPreview() = TilasPreview(dark = true, padded = false) { EditorScreen(previewState, onAction = {}) }
