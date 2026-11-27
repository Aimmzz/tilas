package com.aimcode.tilas.feature.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.CROP_OVERLAY_INSET
import com.aimcode.tilas.core.designsystem.component.CropOverlay
import com.aimcode.tilas.core.designsystem.component.RotatedPageImage
import com.aimcode.tilas.core.designsystem.component.TilasCompactButton
import com.aimcode.tilas.core.designsystem.component.TilasSecondaryButton
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.editor_crop_apply
import com.aimcode.tilas.core.i18n.editor_crop_handle
import com.aimcode.tilas.core.i18n.editor_crop_hint
import com.aimcode.tilas.core.i18n.editor_crop_reset
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PointF
import org.jetbrains.compose.resources.stringResource

/**
 * Mode crop: gambar **asli** (tanpa filter dan crop lama) diputar sesuai halaman, dengan 4 pegangan sudut.
 * Titik disimpan relatif terhadap gambar asli; konversi tampilan ↔ asli lewat [CropGeometry].
 */
@Composable
internal fun CropEditor(
    page: Page,
    corners: List<PointF>,
    enabled: Boolean,
    onAction: (EditorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val aspect = CropGeometry.displayAspect(page.widthPx, page.heightPx, page.rotation).takeIf { it > 0f } ?: DEFAULT_ASPECT
    Column(
        modifier = modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            // Area sentuh melebar [CROP_OVERLAY_INSET] di sekeliling gambar: handle di sudut bisa disentuh penuh
            // dan tidak jatuh di zona gesture back di tepi layar.
            Box {
                RotatedPageImage(
                    imagePath = page.originalPath,
                    rotation = page.rotation,
                    modifier = Modifier.padding(CROP_OVERLAY_INSET).aspectRatio(aspect),
                )
                val handles = (1..CORNERS).map { stringResource(Res.string.editor_crop_handle, it) }
                CropOverlay(
                    corners = corners.map { CropGeometry.toDisplay(it, page.rotation).let { p -> Offset(p.x, p.y) } },
                    onCornerChange = { index, position ->
                        if (enabled) {
                            onAction(EditorAction.MoveCropCorner(index, CropGeometry.toOriginal(PointF(position.x, position.y), page.rotation)))
                        }
                    },
                    handleDescription = { index -> handles[index] },
                    modifier = Modifier.matchParentSize(),
                    inset = CROP_OVERLAY_INSET,
                )
            }
        }
        Text(
            text = stringResource(Res.string.editor_crop_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            TilasSecondaryButton(stringResource(Res.string.editor_crop_reset), { onAction(EditorAction.ResetCrop) }, Modifier.weight(1f))
            TilasCompactButton(
                text = stringResource(Res.string.editor_crop_apply),
                onClick = { onAction(EditorAction.ApplyCrop) },
                enabled = enabled,
                modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
            )
        }
    }
}

private const val DEFAULT_ASPECT = 3f / 4f
private const val CORNERS = 4
