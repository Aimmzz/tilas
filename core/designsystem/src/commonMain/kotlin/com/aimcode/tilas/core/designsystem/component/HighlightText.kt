package com.aimcode.tilas.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.home_title
import com.aimcode.tilas.core.i18n.home_title_highlight
import com.aimcode.tilas.core.i18n.settings_title
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val HIGHLIGHT_TOP = 0.58f
private const val HIGHLIGHT_BOTTOM = 0.92f
private const val STROKE_DELAY_MS = 400L
private const val STROKE_DURATION_MS = 900

/**
 * Teks dengan stabilo `highlight` di 58–92% tinggi baris, di belakang bagian [highlight] dari [text]
 * (seluruh teks kalau [highlight] null atau tidak ditemukan). Animasi "gores" 0,9 s, sekali per layar,
 * dilewati kalau reduced motion.
 */
@Composable
public fun HighlightText(
    text: String,
    modifier: Modifier = Modifier,
    highlight: String? = null,
    style: TextStyle = LocalTextStyle.current,
    animate: Boolean = true,
) {
    val tokens = TilasTheme.tokens
    val reducedMotion = TilasTheme.reducedMotion
    var played by rememberSaveable { mutableStateOf(false) }
    val skipAnimation = !animate || reducedMotion || played
    val progress = remember { Animatable(if (skipAnimation) 1f else 0f) }
    LaunchedEffect(skipAnimation) {
        if (!skipAnimation) {
            delay(STROKE_DELAY_MS)
            progress.animateTo(1f, tween(STROKE_DURATION_MS, easing = FastOutSlowInEasing))
            played = true
        } else {
            progress.snapTo(1f)
        }
    }

    val range = remember(text, highlight) {
        val start = highlight?.let { text.indexOf(it, ignoreCase = true) } ?: -1
        if (start >= 0 && highlight != null) start until start + highlight.length else text.indices
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        style = style,
        color = tokens.ink,
        onTextLayout = { layout = it },
        modifier = modifier.drawBehind {
            val result = layout ?: return@drawBehind
            if (range.isEmpty()) return@drawBehind
            val firstLine = result.getLineForOffset(range.first)
            val lastLine = result.getLineForOffset(range.last)
            val totalWidth = (firstLine..lastLine).sumOf { line -> lineSpan(result, line, range).second.toDouble() }
            var remaining = (totalWidth * progress.value).toFloat()
            for (line in firstLine..lastLine) {
                if (remaining <= 0f) break
                val (left, width) = lineSpan(result, line, range)
                val drawn = width.coerceAtMost(remaining)
                remaining -= drawn
                val top = result.getLineTop(line)
                val height = result.getLineBottom(line) - top
                drawRect(
                    color = tokens.highlight,
                    topLeft = Offset(left, top + height * HIGHLIGHT_TOP),
                    size = Size(drawn, height * (HIGHLIGHT_BOTTOM - HIGHLIGHT_TOP)),
                )
            }
        },
    )
}

/** (kiri, lebar) bagian [range] pada baris [line]. */
private fun lineSpan(result: TextLayoutResult, line: Int, range: IntRange): Pair<Float, Float> {
    val start = maxOf(range.first, result.getLineStart(line))
    val end = minOf(range.last + 1, result.getLineEnd(line, visibleEnd = true))
    if (end <= start) return 0f to 0f
    val left = result.getHorizontalPosition(start, usePrimaryDirection = true)
    val right = result.getHorizontalPosition(end, usePrimaryDirection = true)
    return minOf(left, right) to kotlin.math.abs(right - left)
}

@Preview
@Composable
private fun HighlightTextLightPreview() = TilasPreview(dark = false) { HighlightSample() }

@Preview
@Composable
private fun HighlightTextDarkPreview() = TilasPreview(dark = true) { HighlightSample() }

@Composable
private fun HighlightSample() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HighlightText(
            text = stringResource(Res.string.home_title),
            highlight = stringResource(Res.string.home_title_highlight),
            style = MaterialTheme.typography.headlineLarge,
            animate = false,
        )
        HighlightText(
            text = stringResource(Res.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            animate = false,
        )
    }
}
