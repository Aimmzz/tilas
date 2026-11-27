package com.aimcode.tilas.core.designsystem.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme

private val TrackWidth = 52.dp
private val TrackHeight = 32.dp
private val KnobOff = 18.dp
private val KnobOn = 22.dp
private val KnobInset = 4.dp

/**
 * Switch Tilas: track 52×32 dp, garis 2 dp. Mati: track `surfaceVariant`, knob `onSurfaceVariant`.
 * Nyala: track `primary`, knob `onPrimary`. Area sentuh minimal 48 dp diberikan oleh pemanggil (baris).
 * Kalau [onCheckedChange] null, switch hanya tampilan (baris induk yang toggleable).
 */
@Composable
public fun TilasSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    enabled: Boolean = true,
) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    val reducedMotion = TilasTheme.reducedMotion
    val knobSize = if (checked) KnobOn else KnobOff
    val travel = TrackWidth - tokens.borderThin * 2 - KnobInset * 2
    val knobOffset by animateDpAsState(
        targetValue = if (checked) travel - KnobOn else 0.dp,
        animationSpec = if (reducedMotion) snap() else tween(150),
        label = "switchKnob",
    )
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(TrackWidth, TrackHeight)
            .clip(TilasShapeTokens.Pill)
            .background(if (checked) scheme.primary else scheme.surfaceVariant)
            .border(tokens.borderThin, tokens.outlineStrong, TilasShapeTokens.Pill)
            .then(toggle)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = KnobInset + tokens.borderThin + knobOffset)
                .size(knobSize)
                .clip(CircleShape)
                .background(if (checked) scheme.onPrimary else scheme.onSurfaceVariant),
        )
    }
}

@Preview
@Composable
private fun TilasSwitchLightPreview() = TilasPreview(dark = false) { SwitchSample() }

@Preview
@Composable
private fun TilasSwitchDarkPreview() = TilasPreview(dark = true) { SwitchSample() }

@Composable
private fun SwitchSample() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        TilasSwitch(checked = false, onCheckedChange = {})
        TilasSwitch(checked = true, onCheckedChange = {})
    }
}
