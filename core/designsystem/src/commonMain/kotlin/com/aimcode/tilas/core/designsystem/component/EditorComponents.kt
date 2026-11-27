package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.modifier.hardShadow
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasLightTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.singleLineAutoSize
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.editor_add_page
import com.aimcode.tilas.core.i18n.editor_filter_black_white
import com.aimcode.tilas.core.i18n.editor_filter_grayscale
import com.aimcode.tilas.core.i18n.editor_filter_original
import com.aimcode.tilas.core.i18n.editor_filter_sharp
import com.aimcode.tilas.core.i18n.editor_page_indicator
import com.aimcode.tilas.core.i18n.editor_tool_crop
import com.aimcode.tilas.core.i18n.editor_tool_delete
import com.aimcode.tilas.core.i18n.editor_tool_filter
import com.aimcode.tilas.core.i18n.editor_tool_rescan
import com.aimcode.tilas.core.i18n.editor_tool_rotate
import kotlin.math.hypot
import org.jetbrains.compose.resources.stringResource

/** Tombol toolbar editor (ikon 22 dp + label). Terpilih: `primaryContainer` bergaris. [destructive]: warna `error`. */
@Composable
public fun TilasToolButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val content = when {
        destructive -> scheme.error
        selected -> scheme.onPrimaryContainer
        else -> tokens.ink
    }
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(shape)
            .then(if (selected) Modifier.background(scheme.primaryContainer).border(tokens.borderThin, tokens.outlineStrong, shape) else Modifier)
            .selectable(selected = selected, enabled = enabled, role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        val alpha = if (enabled) 1f else DISABLED_ALPHA
        Icon(icon, contentDescription = null, tint = content.copy(alpha = alpha), modifier = Modifier.size(22.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold),
            color = content.copy(alpha = alpha),
            maxLines = 1,
            autoSize = singleLineAutoSize(MaterialTheme.typography.labelSmall.fontSize),
        )
    }
}

/** Contoh warna di strip filter (bukan pratinjau sungguhan). */
public enum class FilterSwatchStyle { Original, Grayscale, BlackWhite, Sharp }

/** Kotak contoh filter 54 dp + label. Terpilih: garis tebal + bayangan keras. */
@Composable
public fun TilasFilterSwatch(
    style: FilterSwatchStyle,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = TilasTheme.tokens
    val shape = MaterialTheme.shapes.small
    Column(
        modifier = modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = tokens.shadowOffsetSmall, bottom = tokens.shadowOffsetSmall)
                .height(54.dp)
                .then(if (selected) Modifier.hardShadow(shape, tokens.hardShadow, tokens.shadowOffsetSmall) else Modifier)
                .clip(shape)
                .background(style.brush())
                .border(
                    if (selected) tokens.borderThick else 1.5.dp,
                    if (selected) tokens.outlineStrong else MaterialTheme.colorScheme.outline,
                    shape,
                ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold),
            color = tokens.ink,
            maxLines = 1,
            autoSize = singleLineAutoSize(MaterialTheme.typography.labelSmall.fontSize),
        )
    }
}

@Composable
private fun FilterSwatchStyle.brush(): Brush {
    // Contoh "kertas" selalu terang, sama seperti thumbnail halaman.
    val paper = TilasLightTokens.paper
    val ink = TilasLightTokens.ink
    val scheme = MaterialTheme.colorScheme
    return when (this) {
        FilterSwatchStyle.Original -> Brush.linearGradient(listOf(scheme.surfaceContainer, scheme.primaryContainer))
        FilterSwatchStyle.Grayscale -> Brush.linearGradient(listOf(paper, scheme.outline))
        FilterSwatchStyle.BlackWhite -> Brush.linearGradient(0.5f to paper, 0.5f to ink)
        FilterSwatchStyle.Sharp -> Brush.linearGradient(listOf(scheme.primaryContainer, scheme.primary))
    }
}

/** Pil "Halaman X dari N": latar ink, teks putih. */
@Composable
public fun PageIndicatorPill(text: String, modifier: Modifier = Modifier) {
    val tokens = TilasTheme.tokens
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = tokens.paper,
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(tokens.ink)
            .padding(horizontal = 12.dp, vertical = 2.dp),
    )
}

/** Thumbnail di strip halaman (52 × 66 dp) dengan nomor di pojok kiri atas. Terpilih: garis `primary` + bayangan. */
@Composable
public fun PageStripThumb(
    number: Int,
    imagePath: String?,
    contentDescription: String?,
    selected: Boolean,
    modifier: Modifier = Modifier,
    cacheKey: Any? = null,
    lifted: Boolean = false,
) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraSmall
    val accent = if (selected) scheme.primary else tokens.outlineStrong
    Box(modifier = modifier.size(width = STRIP_THUMB_WIDTH + 6.dp, height = STRIP_THUMB_HEIGHT + 6.dp)) {
        Box(
            modifier = Modifier
                .padding(start = 6.dp, top = 6.dp)
                .size(width = STRIP_THUMB_WIDTH, height = STRIP_THUMB_HEIGHT)
                .offset(y = if (selected || lifted) (-3).dp else 0.dp)
                .then(if (selected || lifted) Modifier.hardShadow(shape, accent, tokens.shadowOffsetSmall) else Modifier)
                .clip(shape)
                .background(tokens.paper)
                .border(if (selected) tokens.borderThick else tokens.borderThin, accent, shape),
        ) {
            if (imagePath != null) {
                AsyncImage(
                    model = pageImageModel(imagePath, cacheKey),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = if (selected) scheme.onPrimary else tokens.paper,
            )
        }
    }
}

/** Tombol "+" di strip halaman: saffron, garis putus-putus. */
@Composable
public fun AddPageTile(contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        modifier = modifier
            .padding(start = 6.dp, top = 6.dp)
            .size(width = STRIP_THUMB_WIDTH, height = STRIP_THUMB_HEIGHT)
            .clip(shape)
            .background(scheme.secondary)
            .dashedBorder(tokens.borderThin, tokens.outlineStrong)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(TilasIcons.Plus, contentDescription = null, tint = scheme.onSecondary, modifier = Modifier.size(22.dp))
    }
}

private fun Modifier.dashedBorder(width: Dp, color: Color): Modifier = drawBehind {
    val stroke = width.toPx()
    drawRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(stroke * 3, stroke * 2))),
    )
}

public val STRIP_THUMB_WIDTH: Dp = 52.dp
public val STRIP_THUMB_HEIGHT: Dp = 66.dp

/** Latar kanvas bergaris kotak 22 dp (area pratinjau editor). */
public fun Modifier.canvasGrid(color: Color, spacing: Dp = 22.dp): Modifier = drawBehind {
    val step = spacing.toPx()
    val line = 1.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawRect(color, topLeft = Offset(x, 0f), size = Size(line, size.height))
        x += step
    }
    var y = 0f
    while (y < size.height) {
        drawRect(color, topLeft = Offset(0f, y), size = Size(size.width, line))
        y += step
    }
}

/**
 * Lapisan crop di atas gambar: area di luar quad digelapkan, garis tepi, dan 4 pegangan bulat yang bisa digeser.
 * [corners] berisi 4 titik relatif (0..1) terhadap ukuran lapisan ini, urutan kiri atas → kanan atas → kanan bawah → kiri bawah.
 */
@Composable
public fun CropOverlay(
    corners: List<Offset>,
    onCornerChange: (index: Int, position: Offset) -> Unit,
    handleDescription: (index: Int) -> String,
    modifier: Modifier = Modifier,
    inset: Dp = 0.dp,
) {
    require(corners.size == CORNER_COUNT) { "Crop needs 4 corners" }
    val scheme = MaterialTheme.colorScheme
    val tokens = TilasTheme.tokens
    val latestCorners by rememberUpdatedState(corners)
    val latestChange by rememberUpdatedState(onCornerChange)
    var active by remember { mutableIntStateOf(-1) }
    var layerSize by remember { mutableStateOf(IntSize.Zero) }
    Box(modifier.onSizeChanged { layerSize = it }) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    val touchRadius = HANDLE_TOUCH.toPx()
                    val insetPx = inset.toPx()
                    fun innerWidth() = (size.width - 2 * insetPx).coerceAtLeast(1f)
                    fun innerHeight() = (size.height - 2 * insetPx).coerceAtLeast(1f)
                    detectDragGestures(
                        onDragStart = { start ->
                            active = latestCorners
                                .mapIndexed { i, c ->
                                    i to hypot(insetPx + c.x * innerWidth() - start.x, insetPx + c.y * innerHeight() - start.y)
                                }
                                .filter { it.second <= touchRadius }
                                .minByOrNull { it.second }?.first ?: -1
                        },
                        onDragEnd = { active = -1 },
                        onDragCancel = { active = -1 },
                    ) { change, drag ->
                        val index = active
                        if (index >= 0) {
                            change.consume()
                            val current = latestCorners[index]
                            latestChange(
                                index,
                                Offset(
                                    (current.x + drag.x / innerWidth()).coerceIn(0f, 1f),
                                    (current.y + drag.y / innerHeight()).coerceIn(0f, 1f),
                                ),
                            )
                        }
                    }
                },
        ) {
            val insetPx = inset.toPx()
            val image = Rect(insetPx, insetPx, size.width - insetPx, size.height - insetPx)
            val points = corners.map { Offset(image.left + it.x * image.width, image.top + it.y * image.height) }
            val quad = Path().apply {
                moveTo(points[0].x, points[0].y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
                close()
            }
            val outside = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(image)
                addPath(quad)
            }
            drawPath(outside, scheme.scrim.copy(alpha = SCRIM_ALPHA))
            drawPath(quad, scheme.primary, style = Stroke(tokens.borderThick.toPx()))
            val radius = HANDLE_SIZE.toPx() / 2
            points.forEachIndexed { i, p ->
                val r = if (i == active) radius * ACTIVE_HANDLE_SCALE else radius
                drawCircle(tokens.paper, r, p)
                drawCircle(scheme.primary, r, p, style = Stroke(HANDLE_STROKE.toPx()))
            }
        }
        // Pegangan untuk pembaca layar: di posisi sudut, bisa digeser lewat aksi aksesibilitas.
        val insetPx = with(LocalDensity.current) { inset.toPx() }
        val innerWidth = (layerSize.width - 2 * insetPx).coerceAtLeast(1f)
        val innerHeight = (layerSize.height - 2 * insetPx).coerceAtLeast(1f)
        corners.forEachIndexed { i, c ->
            val center = Offset(insetPx + c.x * innerWidth, insetPx + c.y * innerHeight)
            CropAccessibilityTarget(
                area = Rect(center, 0f),
                description = handleDescription(i),
                onNudge = { dx, dy ->
                    val current = latestCorners[i]
                    latestChange(i, Offset((current.x + dx).coerceIn(0f, 1f), (current.y + dy).coerceIn(0f, 1f)))
                },
            )
        }
    }
}

private const val CORNER_COUNT = 4
private const val SCRIM_ALPHA = 0.35f
private const val ACTIVE_HANDLE_SCALE = 1.3f
private const val DISABLED_ALPHA = 0.4f
private val HANDLE_SIZE = 22.dp
private val HANDLE_STROKE = 3.dp
private val HANDLE_TOUCH = 40.dp

/** Jarak bawaan antara tepi [CropOverlay] dan gambar, supaya handle di sudut bisa disentuh penuh. */
public val CROP_OVERLAY_INSET: Dp = 24.dp

@Preview
@Composable
private fun EditorComponentsLightPreview() = TilasPreview(dark = false) { EditorSample() }

@Preview
@Composable
private fun EditorComponentsDarkPreview() = TilasPreview(dark = true) { EditorSample() }

@Composable
private fun EditorSample() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row {
            TilasToolButton(TilasIcons.Crop, stringResource(Res.string.editor_tool_crop), {}, Modifier.weight(1f))
            TilasToolButton(TilasIcons.Rotate, stringResource(Res.string.editor_tool_rotate), {}, Modifier.weight(1f))
            TilasToolButton(TilasIcons.Filter, stringResource(Res.string.editor_tool_filter), {}, Modifier.weight(1f), selected = true)
            TilasToolButton(TilasIcons.Rescan, stringResource(Res.string.editor_tool_rescan), {}, Modifier.weight(1f))
            TilasToolButton(TilasIcons.Trash, stringResource(Res.string.editor_tool_delete), {}, Modifier.weight(1f), destructive = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TilasFilterSwatch(FilterSwatchStyle.Original, stringResource(Res.string.editor_filter_original), false, {}, Modifier.weight(1f))
            TilasFilterSwatch(FilterSwatchStyle.Grayscale, stringResource(Res.string.editor_filter_grayscale), false, {}, Modifier.weight(1f))
            TilasFilterSwatch(FilterSwatchStyle.BlackWhite, stringResource(Res.string.editor_filter_black_white), false, {}, Modifier.weight(1f))
            TilasFilterSwatch(FilterSwatchStyle.Sharp, stringResource(Res.string.editor_filter_sharp), true, {}, Modifier.weight(1f))
        }
        PageIndicatorPill(stringResource(Res.string.editor_page_indicator, 2, 3))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PageStripThumb(1, null, null, selected = false)
            PageStripThumb(2, null, null, selected = true)
            AddPageTile(stringResource(Res.string.editor_add_page), {})
        }
        Box(Modifier.fillMaxWidth().height(160.dp).canvasGrid(TilasTheme.tokens.canvasGrid)) {
            CropOverlay(
                corners = listOf(Offset(0.1f, 0.1f), Offset(0.9f, 0.15f), Offset(0.85f, 0.9f), Offset(0.15f, 0.85f)),
                onCornerChange = { _, _ -> },
                handleDescription = { "" },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
