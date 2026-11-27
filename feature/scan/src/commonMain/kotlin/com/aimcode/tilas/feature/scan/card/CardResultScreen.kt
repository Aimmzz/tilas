package com.aimcode.tilas.feature.scan.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.HandNote
import com.aimcode.tilas.core.designsystem.component.PagePreview
import com.aimcode.tilas.core.designsystem.component.SectionLabel
import com.aimcode.tilas.core.designsystem.component.ThumbnailShape
import com.aimcode.tilas.core.designsystem.component.TilasIconButton
import com.aimcode.tilas.core.designsystem.component.TilasTopBar
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.card_result_title
import com.aimcode.tilas.core.i18n.card_side_back
import com.aimcode.tilas.core.i18n.card_side_front
import com.aimcode.tilas.core.i18n.common_back
import com.aimcode.tilas.core.i18n.editor_coming_soon
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.feature.scan.labelRes
import org.jetbrains.compose.resources.stringResource

@Composable
fun CardResultScreen(state: CardResultUiState, onAction: (CardResultAction) -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TilasTopBar(
            title = state.cardType?.let { stringResource(it.labelRes) } ?: stringResource(Res.string.card_result_title),
            showDivider = true,
            navigationIcon = {
                TilasIconButton(TilasIcons.Back, stringResource(Res.string.common_back), { onAction(CardResultAction.Back) })
            },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.sides.forEachIndexed { index, page ->
                val label = stringResource(if (index == 0) Res.string.card_side_front else Res.string.card_side_back)
                SectionLabel(label)
                PagePreview(
                    imagePath = page.processedPath,
                    // Sebelum crop ID-1 (M7) gambar bisa berukuran apa saja; pakai rasio aslinya.
                    aspectRatio = if (page.widthPx > 0 && page.heightPx > 0) page.widthPx.toFloat() / page.heightPx else ThumbnailShape.CARD.aspectRatio,
                    contentDescription = label,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            HandNote(stringResource(Res.string.editor_coming_soon), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

private val previewState = CardResultUiState(
    isLoading = false,
    title = "KTP 26 Nov 2026 16.33",
    cardType = CardType.KTP,
    sides = List(2) { index ->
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
            widthPx = 856,
            heightPx = 540,
        )
    },
)

@Preview
@Composable
private fun CardResultLightPreview() = TilasPreview(dark = false, padded = false) { CardResultScreen(previewState, onAction = {}) }

@Preview
@Composable
private fun CardResultDarkPreview() = TilasPreview(dark = true, padded = false) { CardResultScreen(previewState, onAction = {}) }
