package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_cancel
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
    titleAction: String? = null,
    onTitleAction: () -> Unit = onDismissRequest,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tokens = TilasTheme.tokens
    val shape = TilasShapeTokens.SheetTop
    // Garis tepi digambar di dalam konten: modifier milik ModalBottomSheet tidak ikut bergeser bersama sheet,
    // jadi border di sana muncul di posisi yang salah.
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = shape,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = tokens.ink,
        tonalElevation = 0.dp,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().sheetOutline(shape, tokens.borderThick, tokens.outlineStrong),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SheetHandle()
            SheetContent(title = title, titleAction = titleAction, onTitleAction = onTitleAction, content = content)
        }
    }
}

/**
 * Garis atas + sisi sheet. Bagian bawah outline digambar jauh di luar konten supaya terpotong oleh sheet:
 * garis sisi menerus sampai tepi bawah layar dan tidak ada garis bawah.
 */
private fun Modifier.sheetOutline(shape: Shape, width: Dp, color: Color): Modifier = drawBehind {
    val stroke = width.toPx()
    val overflow = size.height + OUTLINE_OVERFLOW.toPx()
    val outline = shape.createOutline(Size(size.width - stroke, overflow), layoutDirection, this)
    translate(left = stroke / 2, top = stroke / 2) {
        drawOutline(outline, color, style = Stroke(stroke))
    }
}

private val OUTLINE_OVERFLOW = 200.dp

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
private fun SheetContent(
    title: String?,
    titleAction: String?,
    onTitleAction: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 18.dp)) {
        if (title != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                if (titleAction != null) {
                    Text(
                        text = titleAction,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(TilasShapeTokens.Pill)
                            .clickable(role = Role.Button, onClick = onTitleAction)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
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
            .sheetOutline(shape, tokens.borderThick, tokens.outlineStrong),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SheetHandle()
        SheetContent(title = stringResource(Res.string.settings_section_documents), titleAction = stringResource(Res.string.common_cancel), onTitleAction = {}) {
            Text(stringResource(Res.string.settings_tagline), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
