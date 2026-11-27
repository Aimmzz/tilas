package com.aimcode.tilas.feature.documents.placeholder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.EmptyState
import com.aimcode.tilas.core.designsystem.component.HighlightText
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_scan
import com.aimcode.tilas.core.i18n.folders_empty_note
import com.aimcode.tilas.core.i18n.folders_empty_title
import com.aimcode.tilas.core.i18n.folders_title
import com.aimcode.tilas.core.i18n.home_empty_note
import com.aimcode.tilas.core.i18n.home_empty_title
import com.aimcode.tilas.core.i18n.home_subtitle_local
import com.aimcode.tilas.core.i18n.home_title
import com.aimcode.tilas.core.i18n.home_title_highlight
import org.jetbrains.compose.resources.stringResource

// Placeholder shell M1. Diganti layar Beranda & Folder sungguhan di M3.

@Composable
fun HomePlaceholderScreen(contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        HighlightText(
            text = stringResource(Res.string.home_title),
            highlight = stringResource(Res.string.home_title_highlight),
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = stringResource(Res.string.home_subtitle_local),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        EmptyState(
            title = stringResource(Res.string.home_empty_title),
            note = stringResource(Res.string.home_empty_note),
            actionText = stringResource(Res.string.common_scan),
            actionIcon = TilasIcons.Scan,
            onAction = {}, // Sheet pilih mode scan datang di M4.
        )
    }
}

@Composable
fun FoldersPlaceholderScreen(contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp, vertical = 18.dp),
    ) {
        Text(
            text = stringResource(Res.string.folders_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TilasTheme.tokens.ink,
        )
        EmptyState(
            title = stringResource(Res.string.folders_empty_title),
            note = stringResource(Res.string.folders_empty_note),
        )
    }
}

@Preview
@Composable
private fun HomePlaceholderLightPreview() = TilasPreview(dark = false, padded = false) {
    HomePlaceholderScreen(PaddingValues())
}

@Preview
@Composable
private fun HomePlaceholderDarkPreview() = TilasPreview(dark = true, padded = false) {
    HomePlaceholderScreen(PaddingValues())
}

@Preview
@Composable
private fun FoldersPlaceholderLightPreview() = TilasPreview(dark = false, padded = false) {
    FoldersPlaceholderScreen(PaddingValues())
}

@Preview
@Composable
private fun FoldersPlaceholderDarkPreview() = TilasPreview(dark = true, padded = false) {
    FoldersPlaceholderScreen(PaddingValues())
}
