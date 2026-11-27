package com.aimcode.tilas.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.HandNote
import com.aimcode.tilas.core.designsystem.component.PagePreview
import com.aimcode.tilas.core.designsystem.component.TilasIconButton
import com.aimcode.tilas.core.designsystem.component.TilasTopBar
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_back
import com.aimcode.tilas.core.i18n.editor_coming_soon
import com.aimcode.tilas.core.i18n.editor_page_indicator
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import org.jetbrains.compose.resources.stringResource

@Composable
fun EditorScreen(state: EditorUiState, onAction: (EditorAction) -> Unit, startPage: Int = 0) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TilasTopBar(
            title = state.title,
            showDivider = true,
            navigationIcon = {
                TilasIconButton(TilasIcons.Back, stringResource(Res.string.common_back), { onAction(EditorAction.Back) })
            },
        )
        if (state.pages.isNotEmpty()) {
            val pagerState = rememberPagerState(initialPage = startPage.coerceIn(0, state.pages.lastIndex)) { state.pages.size }
            HorizontalPager(
                state = pagerState,
                key = { state.pages[it].id },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { index ->
                val page = state.pages[index]
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    PagePreview(
                        imagePath = page.processedPath,
                        aspectRatio = page.aspectRatio(),
                        contentDescription = stringResource(Res.string.editor_page_indicator, index + 1, state.pages.size),
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.editor_page_indicator, pagerState.currentPage + 1, state.pages.size),
                    style = MaterialTheme.typography.titleSmall,
                    color = TilasTheme.tokens.ink,
                )
                HandNote(stringResource(Res.string.editor_coming_soon), textAlign = TextAlign.Center)
            }
        }
    }
}

private fun Page.aspectRatio(): Float = if (widthPx > 0 && heightPx > 0) widthPx.toFloat() / heightPx else 0f

private val previewState = EditorUiState(
    isLoading = false,
    title = "Scan 26 Nov 2026 16.33",
    pages = List(3) { index ->
        Page(
            id = "p$index",
            documentId = "d1",
            index = index,
            originalPath = "",
            processedPath = "",
            thumbPath = "",
            filter = PageFilter.ORIGINAL,
            rotation = 0,
            crop = null,
            widthPx = 2480,
            heightPx = 3508,
        )
    },
)

@Preview
@Composable
private fun EditorLightPreview() = TilasPreview(dark = false, padded = false) { EditorScreen(previewState, onAction = {}) }

@Preview
@Composable
private fun EditorDarkPreview() = TilasPreview(dark = true, padded = false) { EditorScreen(previewState, onAction = {}) }
