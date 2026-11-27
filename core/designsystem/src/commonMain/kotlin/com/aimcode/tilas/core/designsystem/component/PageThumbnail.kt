package com.aimcode.tilas.core.designsystem.component

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasLightTokens
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme

/** Rasio thumbnail: dokumen 4:5, kartu ID-1 1,586:1. */
public enum class ThumbnailShape(public val aspectRatio: Float) {
    DOCUMENT(4f / 5f),
    CARD(85.6f / 54f),
}

private const val SKELETON_LINE_ALPHA = 0.25f

/**
 * Thumbnail halaman: latar `paper` (tetap terang di mode gelap), garis 1,5 dp, radius 4,
 * badge jumlah halaman saffron 22 dp di pojok kanan bawah. Tanpa [imagePath]: kerangka garis.
 * Parent perlu ruang ±8 dp di kanan/bawah untuk badge.
 */
@Composable
public fun PageThumbnail(
    imagePath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: ThumbnailShape = ThumbnailShape.DOCUMENT,
    pageCount: Int? = null,
    cacheKey: Any? = null,
) {
    val tokens = TilasTheme.tokens
    val thumbShape = MaterialTheme.shapes.extraSmall
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(shape.aspectRatio)
                .clip(thumbShape)
                .background(tokens.paper)
                .border(1.5.dp, tokens.outlineStrong, thumbShape),
        ) {
            if (imagePath != null) {
                AsyncImage(
                    model = pageImageModel(imagePath, cacheKey),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                SkeletonLines()
            }
        }
        if (pageCount != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 8.dp)
                    .heightIn(min = 22.dp)
                    .widthIn(min = 22.dp)
                    .clip(TilasShapeTokens.Pill)
                    .background(MaterialTheme.colorScheme.secondary)
                    .border(1.5.dp, tokens.outlineStrong, TilasShapeTokens.Pill)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = pageCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSecondary,
                )
            }
        }
    }
}

/**
 * Pratinjau satu halaman penuh (editor, hasil kartu): kertas `paper`, garis 2 dp, radius 4, gambar utuh ([ContentScale.Fit]).
 * [aspectRatio] = lebar / tinggi halaman. [cacheKey] berubah setiap kali file gambar ditulis ulang.
 */
@Composable
public fun PagePreview(
    imagePath: String,
    aspectRatio: Float,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    cacheKey: Any? = null,
) {
    val tokens = TilasTheme.tokens
    val shape = MaterialTheme.shapes.extraSmall
    AsyncImage(
        model = pageImageModel(imagePath, cacheKey),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .aspectRatio(aspectRatio.takeIf { it > 0f } ?: ThumbnailShape.DOCUMENT.aspectRatio)
            .clip(shape)
            .background(tokens.paper)
            .border(tokens.borderThin, tokens.outlineStrong, shape),
    )
}

/**
 * Gambar halaman yang diputar [rotation] derajat searah jarum jam, mengisi penuh induknya. Induk harus berasio
 * gambar setelah diputar; untuk 90/270 gambar diukur dengan lebar dan tinggi tertukar lalu diputar di tengah.
 */
@Composable
public fun RotatedPageImage(imagePath: String, rotation: Int, modifier: Modifier = Modifier) {
    AsyncImage(
        model = imagePath,
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = modifier.layout { measurable, constraints ->
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            val swap = ((rotation % 360) + 360) % 180 == 90
            val placeable = measurable.measure(Constraints.fixed(if (swap) height else width, if (swap) width else height))
            layout(width, height) {
                placeable.placeWithLayer((width - placeable.width) / 2, (height - placeable.height) / 2) {
                    rotationZ = rotation.toFloat()
                }
            }
        },
    )
}

@Composable
private fun SkeletonLines() {
    // Garis "tulisan" di atas kertas: warna kertas tetap terang, jadi pakai ink dari palet terang.
    val lineColor = TilasLightTokens.ink
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 7.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.fillMaxWidth(0.7f).height(4.dp).clip(TilasShapeTokens.Pill).background(lineColor))
        repeat(2) {
            Box(Modifier.fillMaxWidth().height(3.dp).clip(TilasShapeTokens.Pill).background(lineColor.copy(alpha = SKELETON_LINE_ALPHA)))
        }
        Box(Modifier.fillMaxWidth(0.8f).height(3.dp).clip(TilasShapeTokens.Pill).background(lineColor.copy(alpha = SKELETON_LINE_ALPHA)))
    }
}

@Preview
@Composable
private fun PageThumbnailLightPreview() = TilasPreview(dark = false) { ThumbnailSample() }

@Preview
@Composable
private fun PageThumbnailDarkPreview() = TilasPreview(dark = true) { ThumbnailSample() }

@Composable
private fun ThumbnailSample() {
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)) {
        PageThumbnail(imagePath = null, contentDescription = null, pageCount = 3, modifier = Modifier.width(56.dp))
        PageThumbnail(
            imagePath = null,
            contentDescription = null,
            shape = ThumbnailShape.CARD,
            pageCount = 2,
            modifier = Modifier.width(96.dp),
        )
    }
}
