package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.a11y_move_down
import com.aimcode.tilas.core.i18n.a11y_move_left
import com.aimcode.tilas.core.i18n.a11y_move_right
import com.aimcode.tilas.core.i18n.a11y_move_up
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Target pembaca layar untuk crop: kotak tak terlihat di [area] (piksel lapisan) dengan aksi "geser kiri/kanan/atas/
 * bawah". Satu aksi = [NUDGE_STEP] dari ukuran gambar. Seret jari tetap ditangani lapisan crop di bawahnya.
 */
@Composable
internal fun CropAccessibilityTarget(
    area: Rect,
    description: String,
    onNudge: (dx: Float, dy: Float) -> Unit,
    minSize: Dp = 48.dp,
) {
    val density = LocalDensity.current
    val minPx = with(density) { minSize.toPx() }
    val width = maxOf(area.width, minPx)
    val height = maxOf(area.height, minPx)
    val left = area.center.x - width / 2
    val top = area.center.y - height / 2
    val labels = listOf(
        stringResource(Res.string.a11y_move_left) to (-NUDGE_STEP to 0f),
        stringResource(Res.string.a11y_move_right) to (NUDGE_STEP to 0f),
        stringResource(Res.string.a11y_move_up) to (0f to -NUDGE_STEP),
        stringResource(Res.string.a11y_move_down) to (0f to NUDGE_STEP),
    )
    Box(
        Modifier
            .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
            .size(with(density) { width.toDp() }, with(density) { height.toDp() })
            .semantics {
                contentDescription = description
                customActions = labels.map { (label, delta) ->
                    CustomAccessibilityAction(label) {
                        onNudge(delta.first, delta.second)
                        true
                    }
                }
            },
    )
}

/** Langkah geser lewat pembaca layar: 2% ukuran gambar. */
internal const val NUDGE_STEP: Float = 0.02f
