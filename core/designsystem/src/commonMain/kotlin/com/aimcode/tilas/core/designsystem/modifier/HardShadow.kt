package com.aimcode.tilas.core.designsystem.modifier

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.theme.LocalReducedMotion

private val PressShift = 2.dp
private const val PRESS_DURATION_MS = 100

/**
 * Bayangan keras ala neo-brutal: bentuk yang sama digeser ke kanan-bawah, warna solid.
 * Pasang SEBELUM background/border. Parent jangan clip, dan beri ruang ekstra (padding end/bottom = offset).
 */
public fun Modifier.hardShadow(
    shape: Shape,
    color: Color,
    offset: Dp = 4.dp,
): Modifier = this.drawBehind {
    if (offset <= 0.dp) return@drawBehind
    val outline = shape.createOutline(size, layoutDirection, this)
    val px = offset.toPx()
    translate(left = px, top = px) {
        drawOutline(outline = outline, color = color)
    }
}

/**
 * Versi interaktif: saat ditekan, komponen "masuk" (bergeser 2 dp) dan bayangan mengecil.
 * Hormati reduced motion: tanpa animasi kalau animasi sistem dimatikan.
 */
@Composable
public fun Modifier.pressableHardShadow(
    interactionSource: MutableInteractionSource,
    shape: Shape,
    color: Color,
    offset: Dp = 4.dp,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = LocalReducedMotion.current
    val shift by animateDpAsState(
        targetValue = if (pressed) PressShift else 0.dp,
        animationSpec = if (reducedMotion) snap() else tween(PRESS_DURATION_MS),
        label = "pressShift",
    )
    return this
        .offset(x = shift, y = shift)
        .hardShadow(shape = shape, color = color, offset = offset - shift)
}
