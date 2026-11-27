package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.scaledMaxLines
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.card_cvv_tip
import com.aimcode.tilas.core.i18n.card_privacy_note
import com.aimcode.tilas.core.i18n.card_sheet_caption
import com.aimcode.tilas.core.i18n.card_side_back
import com.aimcode.tilas.core.i18n.card_side_front
import com.aimcode.tilas.core.i18n.card_status_done
import com.aimcode.tilas.core.i18n.card_status_needs_crop
import com.aimcode.tilas.core.i18n.card_status_skipped
import kotlin.math.hypot
import org.jetbrains.compose.resources.stringResource

/** Status satu sisi kartu di layar hasil. */
public enum class CardSideState { Done, NeedsCrop, Missing }

/**
 * Tile status sisi kartu ("Sisi depan ✓"). Selesai: latar emerald. Perlu dipotong: latar coral. Belum ada: latar
 * kartu dengan ikon tambah. [statusText] dibacakan pembaca layar dan tampil untuk status selain selesai.
 */
@Composable
public fun CardSideStatus(
    label: String,
    state: CardSideState,
    statusText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = TilasTheme.tokens
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val (container, content, badge, badgeContent, icon) = when (state) {
        CardSideState.Done -> StatusColors(tokens.emeraldContainer, tokens.onEmeraldContainer, tokens.emerald, scheme.onPrimary, TilasIcons.Check)
        CardSideState.NeedsCrop -> StatusColors(scheme.tertiaryContainer, scheme.onTertiaryContainer, scheme.tertiary, scheme.onTertiary, TilasIcons.Crop)
        CardSideState.Missing -> StatusColors(tokens.cardSurface, tokens.ink, scheme.surfaceVariant, tokens.ink, TilasIcons.Plus)
    }
    Row(
        modifier = modifier
            .clip(shape)
            .background(container)
            .border(tokens.borderThin, tokens.outlineStrong, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label, $statusText" },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(26.dp).clip(CircleShape).background(badge), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = badgeContent, modifier = Modifier.size(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = content, maxLines = scaledMaxLines(), overflow = TextOverflow.Ellipsis)
            if (state != CardSideState.Done) {
                Text(statusText, style = MaterialTheme.typography.labelSmall, color = content, maxLines = scaledMaxLines(), overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private data class StatusColors(
    val container: Color,
    val content: Color,
    val badge: Color,
    val badgeContent: Color,
    val icon: ImageVector,
)

/** Satu gambar di [PaperSheetPreview]. Posisi relatif 0..1 terhadap lebar dan tinggi kertas. */
public data class SheetImage(
    val imagePath: String,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val contentDescription: String?,
    val cacheKey: Any? = null,
)

/**
 * Pratinjau selembar kertas (mis. A4 berisi kartu ukuran asli) di atas kanvas bergaris. [paperAspect] = lebar / tinggi.
 * [caption] tampil kecil di pojok kiri bawah kertas.
 */
@Composable
public fun PaperSheetPreview(
    paperAspect: Float,
    images: List<SheetImage>,
    caption: String,
    modifier: Modifier = Modifier,
    paperWidth: Dp = 236.dp,
) {
    val tokens = TilasTheme.tokens
    val shape = MaterialTheme.shapes.large
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .canvasGrid(tokens.canvasGrid)
            .border(tokens.borderThin, tokens.outlineStrong, shape)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            Modifier
                .width(paperWidth)
                .aspectRatio(paperAspect)
                .shadow(PAPER_ELEVATION, clip = false)
                .background(Color.White),
        ) {
            images.forEach { image ->
                AsyncImage(
                    model = pageImageModel(image.imagePath, image.cacheKey),
                    contentDescription = image.contentDescription,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset(x = maxWidth * image.left, y = maxHeight * image.top)
                        .size(width = maxWidth * image.width, height = maxHeight * image.height)
                        .border(CARD_OUTLINE, tokens.outlineStrong.copy(alpha = CARD_OUTLINE_ALPHA)),
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                // Kertas selalu putih, jadi teksnya memakai ink terang di kedua tema.
                color = INK_ON_PAPER,
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
            )
        }
    }
}

/** Kotak info berwarna (mis. catatan privasi kartu, tip CVV): ikon + teks, latar `tertiaryContainer` atau netral. */
@Composable
public fun TilasNotice(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    emphasized: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val container = if (emphasized) scheme.tertiaryContainer else scheme.secondaryContainer
    val content = if (emphasized) scheme.onTertiaryContainer else scheme.onSecondaryContainer
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(container)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = content, modifier = Modifier.weight(1f))
    }
}

/**
 * Bingkai crop berasio tetap di atas gambar. Area di luar bingkai digelapkan; geser di dalam bingkai untuk memindah,
 * tarik sudut untuk mengubah ukuran. [frame] relatif 0..1 terhadap gambar; perubahan dikirim sebagai selisih relatif
 * dan rasio dijaga oleh pemanggil. Sudut: 0 kiri atas, 1 kanan atas, 2 kanan bawah, 3 kiri bawah.
 */
@Composable
public fun CardCropOverlay(
    frame: Rect,
    onMove: (dx: Float, dy: Float) -> Unit,
    onResize: (corner: Int, dx: Float, dy: Float) -> Unit,
    handleDescription: (corner: Int) -> String,
    frameDescription: String,
    modifier: Modifier = Modifier,
    inset: Dp = CROP_OVERLAY_INSET,
) {
    val scheme = MaterialTheme.colorScheme
    val tokens = TilasTheme.tokens
    val latestFrame by rememberUpdatedState(frame)
    val latestMove by rememberUpdatedState(onMove)
    val latestResize by rememberUpdatedState(onResize)
    var active by remember { mutableIntStateOf(NONE) }
    var layerSize by remember { mutableStateOf(IntSize.Zero) }
    Box(modifier.onSizeChanged { layerSize = it }) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    val touch = HANDLE_TOUCH.toPx()
                    val insetPx = inset.toPx()
                    fun innerWidth() = (size.width - 2 * insetPx).coerceAtLeast(1f)
                    fun innerHeight() = (size.height - 2 * insetPx).coerceAtLeast(1f)
                    detectDragGestures(
                        onDragStart = { start ->
                            val f = latestFrame
                            val corners = f.corners().map { Offset(insetPx + it.x * innerWidth(), insetPx + it.y * innerHeight()) }
                            val corner = corners.indices
                                .map { it to hypot(corners[it].x - start.x, corners[it].y - start.y) }
                                .filter { it.second <= touch }
                                .minByOrNull { it.second }?.first
                            val x = (start.x - insetPx) / innerWidth()
                            val y = (start.y - insetPx) / innerHeight()
                            active = corner ?: if (f.contains(Offset(x, y))) MOVE else NONE
                        },
                        onDragEnd = { active = NONE },
                        onDragCancel = { active = NONE },
                    ) { change, drag ->
                        val dx = drag.x / innerWidth()
                        val dy = drag.y / innerHeight()
                        when (val current = active) {
                            NONE -> Unit
                            MOVE -> {
                                change.consume()
                                latestMove(dx, dy)
                            }
                            else -> {
                                change.consume()
                                latestResize(current, dx, dy)
                            }
                        }
                    }
                },
        ) {
            val insetPx = inset.toPx()
            val image = Rect(insetPx, insetPx, size.width - insetPx, size.height - insetPx)
            val box = Rect(
                image.left + frame.left * image.width,
                image.top + frame.top * image.height,
                image.left + frame.right * image.width,
                image.top + frame.bottom * image.height,
            )
            val outside = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(image)
                addRect(box)
            }
            drawPath(outside, scheme.scrim.copy(alpha = FRAME_SCRIM_ALPHA))
            drawRect(scheme.primary, box.topLeft, box.size, style = Stroke(tokens.borderThick.toPx()))
            val radius = FRAME_HANDLE.toPx() / 2
            listOf(box.topLeft, box.topRight, box.bottomRight, box.bottomLeft).forEachIndexed { i, p ->
                val r = if (i == active) radius * FRAME_ACTIVE_SCALE else radius
                drawCircle(tokens.paper, r, p)
                drawCircle(scheme.primary, r, p, style = Stroke(FRAME_HANDLE_STROKE.toPx()))
            }
        }
        // Target pembaca layar: bingkai (geser) dan 4 sudut (ubah ukuran), di posisi sebenarnya.
        val insetPx = with(LocalDensity.current) { inset.toPx() }
        val innerWidth = (layerSize.width - 2 * insetPx).coerceAtLeast(1f)
        val innerHeight = (layerSize.height - 2 * insetPx).coerceAtLeast(1f)
        fun toLayer(p: Offset) = Offset(insetPx + p.x * innerWidth, insetPx + p.y * innerHeight)
        CropAccessibilityTarget(
            area = Rect(toLayer(frame.topLeft), toLayer(frame.bottomRight)),
            description = frameDescription,
            onNudge = { dx, dy -> latestMove(dx, dy) },
        )
        frame.corners().forEachIndexed { i, corner ->
            CropAccessibilityTarget(
                area = Rect(toLayer(corner), 0f),
                description = handleDescription(i),
                onNudge = { dx, dy -> latestResize(i, dx, dy) },
            )
        }
    }
}

private fun Rect.corners() = listOf(topLeft, topRight, bottomRight, bottomLeft)

private const val NONE = -1
private const val MOVE = -2
private const val CORNERS = 4
private const val FRAME_SCRIM_ALPHA = 0.45f
private const val FRAME_ACTIVE_SCALE = 1.3f
private const val CARD_OUTLINE_ALPHA = 0.25f
private val FRAME_HANDLE = 22.dp
private val FRAME_HANDLE_STROKE = 3.dp
private val HANDLE_TOUCH = 40.dp
private val PAPER_ELEVATION = 6.dp
private val CARD_OUTLINE = 0.5.dp
private val INK_ON_PAPER = Color(0xFF454B6B)

@Preview
@Composable
private fun CardComponentsLightPreview() = TilasPreview(dark = false) { CardSample() }

@Preview
@Composable
private fun CardComponentsDarkPreview() = TilasPreview(dark = true) { CardSample() }

@Composable
private fun CardSample() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CardSideStatus(stringResource(Res.string.card_side_front), CardSideState.Done, stringResource(Res.string.card_status_done), {}, Modifier.weight(1f))
            CardSideStatus(stringResource(Res.string.card_side_back), CardSideState.NeedsCrop, stringResource(Res.string.card_status_needs_crop), {}, Modifier.weight(1f))
        }
        CardSideStatus(stringResource(Res.string.card_side_back), CardSideState.Missing, stringResource(Res.string.card_status_skipped), {})
        PaperSheetPreview(
            paperAspect = 595f / 842f,
            images = listOf(
                SheetImage("", 0.296f, 0.084f, 0.408f, 0.182f, null),
                SheetImage("", 0.296f, 0.299f, 0.408f, 0.182f, null),
            ),
            caption = stringResource(Res.string.card_sheet_caption),
        )
        TilasNotice(stringResource(Res.string.card_privacy_note), TilasIcons.Lock)
        TilasNotice(stringResource(Res.string.card_cvv_tip), TilasIcons.Info, emphasized = false)
        Box(Modifier.fillMaxWidth().height(160.dp).canvasGrid(TilasTheme.tokens.canvasGrid)) {
            CardCropOverlay(Rect(0.15f, 0.2f, 0.85f, 0.75f), { _, _ -> }, { _, _, _ -> }, { "" }, "", Modifier.fillMaxSize())
        }
    }
}
