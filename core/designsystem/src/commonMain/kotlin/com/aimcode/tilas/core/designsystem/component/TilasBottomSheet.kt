package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.settings_section_documents
import com.aimcode.tilas.core.i18n.settings_tagline
import org.jetbrains.compose.resources.stringResource

private const val HANDLE_ALPHA = 0.6f

/**
 * Bottom sheet Tilas: latar `background`, garis 2,5 dp, radius atas 28, handle 40×5.
 * Sheet adalah bagian dari state layar pemanggil (bukan destinasi navigasi).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun TilasBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = TilasTheme.tokens
    val shape = TilasShapeTokens.SheetTop
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier.border(tokens.borderThick, tokens.outlineStrong, shape),
        sheetState = sheetState,
        shape = shape,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = tokens.ink,
        tonalElevation = 0.dp,
        dragHandle = { SheetHandle() },
    ) {
        SheetContent(title = title, content = content)
    }
}

@Composable
private fun SheetHandle() {
    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 6.dp)
            .size(width = 40.dp, height = 5.dp)
            .clip(TilasShapeTokens.Pill)
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = HANDLE_ALPHA)),
    )
}

@Composable
private fun SheetContent(title: String?, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 18.dp)) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 14.dp),
            )
        }
        content()
    }
}

// Preview menampilkan isi sheet tanpa ModalBottomSheet (dialog tidak bisa dirender di preview).
@Preview
@Composable
private fun TilasBottomSheetLightPreview() = TilasPreview(dark = false, padded = false) { SheetSample() }

@Preview
@Composable
private fun TilasBottomSheetDarkPreview() = TilasPreview(dark = true, padded = false) { SheetSample() }

@Composable
private fun SheetSample() {
    val tokens = TilasTheme.tokens
    val shape = TilasShapeTokens.SheetTop
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.background)
            .border(tokens.borderThick, tokens.outlineStrong, shape),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SheetHandle()
        SheetContent(title = stringResource(Res.string.settings_section_documents)) {
            Text(stringResource(Res.string.settings_tagline), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
