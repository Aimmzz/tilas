package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasLightTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_scan
import com.aimcode.tilas.core.i18n.home_empty_note
import com.aimcode.tilas.core.i18n.home_empty_title
import org.jetbrains.compose.resources.stringResource

/**
 * Empty state: ilustrasi garis (stroke 2,5 dp, ink), judul `titleMedium`, [HandNote], tombol utama opsional.
 */
@Composable
public fun EmptyState(
    title: String,
    note: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    actionIcon: ImageVector? = null,
    onAction: () -> Unit = {},
) {
    val ink = TilasTheme.tokens.ink
    val paper = TilasTheme.tokens.paper
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Canvas(modifier = Modifier.size(width = 120.dp, height = 110.dp)) {
            drawEmptyIllustration(ink = ink, paper = paper)
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = ink, textAlign = TextAlign.Center)
        HandNote(note, tilted = true, textAlign = TextAlign.Center)
        if (actionText != null) {
            TilasPrimaryButton(
                text = actionText,
                onClick = onAction,
                icon = actionIcon,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/** Lembar kertas dengan sudut bingkai scan di sekelilingnya. */
private fun DrawScope.drawEmptyIllustration(ink: androidx.compose.ui.graphics.Color, paper: androidx.compose.ui.graphics.Color) {
    val stroke = 2.5.dp.toPx()
    val sheetW = size.width * 0.5f
    val sheetH = size.height * 0.72f
    val left = (size.width - sheetW) / 2
    val top = (size.height - sheetH) / 2
    val radius = CornerRadius(4.dp.toPx())
    drawRoundRect(paper, Offset(left, top), Size(sheetW, sheetH), radius)
    drawRoundRect(ink, Offset(left, top), Size(sheetW, sheetH), radius, style = Stroke(stroke))
    // Kertas selalu terang (juga di mode gelap), jadi "tulisan" di atasnya memakai ink palet terang.
    val paperInk = TilasLightTokens.ink
    val lineX = left + sheetW * 0.18f
    listOf(0.22f to 0.6f, 0.38f to 0.64f, 0.52f to 0.5f, 0.66f to 0.58f).forEach { (y, w) ->
        drawLine(
            paperInk,
            Offset(lineX, top + sheetH * y),
            Offset(lineX + sheetW * w, top + sheetH * y),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
    val arm = size.minDimension * 0.14f
    val inset = stroke
    val corners = listOf(
        Offset(inset, inset) to Offset(1f, 1f),
        Offset(size.width - inset, inset) to Offset(-1f, 1f),
        Offset(inset, size.height - inset) to Offset(1f, -1f),
        Offset(size.width - inset, size.height - inset) to Offset(-1f, -1f),
    )
    corners.forEach { (p, d) ->
        drawLine(ink, p, Offset(p.x + arm * d.x, p.y), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(ink, p, Offset(p.x, p.y + arm * d.y), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Preview
@Composable
private fun EmptyStateLightPreview() = TilasPreview(dark = false) { EmptySample() }

@Preview
@Composable
private fun EmptyStateDarkPreview() = TilasPreview(dark = true) { EmptySample() }

@Composable
private fun EmptySample() {
    EmptyState(
        title = stringResource(Res.string.home_empty_title),
        note = stringResource(Res.string.home_empty_note),
        actionText = stringResource(Res.string.common_scan),
        actionIcon = TilasIcons.Scan,
    )
}
