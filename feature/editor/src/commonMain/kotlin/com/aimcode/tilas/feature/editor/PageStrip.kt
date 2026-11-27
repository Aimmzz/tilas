package com.aimcode.tilas.feature.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.aimcode.tilas.core.designsystem.component.AddPageTile
import com.aimcode.tilas.core.designsystem.component.HandNote
import com.aimcode.tilas.core.designsystem.component.PageStripThumb
import com.aimcode.tilas.core.designsystem.component.STRIP_THUMB_WIDTH
import com.aimcode.tilas.core.designsystem.component.SectionLabel
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.editor_add_page
import com.aimcode.tilas.core.i18n.editor_page_number
import com.aimcode.tilas.core.i18n.editor_pages_hint
import com.aimcode.tilas.core.i18n.editor_pages_label
import com.aimcode.tilas.core.model.Page
import org.jetbrains.compose.resources.stringResource

/**
 * Strip halaman: ketuk untuk memilih, **tahan lalu geser** untuk mengurutkan, "+" untuk menambah halaman.
 * Urutan sementara disimpan lokal selama diseret; [onReorder] dipanggil sekali saat jari diangkat.
 */
@Composable
internal fun PageStrip(
    pages: List<Page>,
    currentIndex: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
    onReorder: (List<String>) -> Unit,
    onAddPage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = TilasTheme.tokens
    var order by remember { mutableStateOf(pages) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    // Ikuti data terbaru kecuali sedang menyeret.
    LaunchedEffect(pages) { if (draggingId == null) order = pages }
    val latestOrder by rememberUpdatedState(order)
    val latestPages by rememberUpdatedState(pages)
    val latestReorder by rememberUpdatedState(onReorder)
    val slot = with(LocalDensity.current) { (STRIP_THUMB_WIDTH + SLOT_EXTRA).toPx() }
    val listState = rememberLazyListState()
    val reducedMotion = TilasTheme.reducedMotion
    LaunchedEffect(currentIndex) {
        if (draggingId == null && currentIndex in pages.indices) {
            if (reducedMotion) listState.scrollToItem(currentIndex) else listState.animateScrollToItem(currentIndex)
        }
    }

    Column(modifier.background(MaterialTheme.colorScheme.surfaceContainer)) {
        HorizontalDivider(thickness = tokens.borderThin, color = tokens.outlineStrong)
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(stringResource(Res.string.editor_pages_label), Modifier.weight(1f))
            HandNote(stringResource(Res.string.editor_pages_hint))
        }
        LazyRow(
            state = listState,
            userScrollEnabled = draggingId == null,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(order, key = { _, page -> page.id }) { index, page ->
                val dragging = page.id == draggingId
                PageStripThumb(
                    number = index + 1,
                    imagePath = page.thumbPath,
                    contentDescription = stringResource(Res.string.editor_page_number, index + 1),
                    selected = pages.getOrNull(currentIndex)?.id == page.id,
                    cacheKey = page.cacheKey(),
                    lifted = dragging,
                    modifier = Modifier
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer { translationX = if (dragging) dragOffset else 0f }
                        .then(if (dragging || reducedMotion) Modifier else Modifier.animateItem())
                        .clickable(enabled = enabled, role = Role.Tab) { onSelect(latestPages.indexOfFirst { it.id == page.id }) }
                        .pointerInput(page.id, enabled) {
                            if (!enabled) return@pointerInput
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    draggingId = page.id
                                    dragOffset = 0f
                                },
                                onDragEnd = {
                                    draggingId = null
                                    dragOffset = 0f
                                    val ids = latestOrder.map { it.id }
                                    if (ids != latestPages.map { it.id }) latestReorder(ids)
                                },
                                onDragCancel = {
                                    draggingId = null
                                    dragOffset = 0f
                                    order = latestPages
                                },
                            ) { change, amount ->
                                change.consume()
                                dragOffset += amount.x
                                val from = latestOrder.indexOfFirst { it.id == page.id }
                                val to = when {
                                    dragOffset > slot / 2 && from < latestOrder.lastIndex -> from + 1
                                    dragOffset < -slot / 2 && from > 0 -> from - 1
                                    else -> from
                                }
                                if (to != from) {
                                    order = latestOrder.toMutableList().apply { add(to, removeAt(from)) }
                                    dragOffset -= if (to > from) slot else -slot
                                }
                            }
                        },
                )
            }
            item(key = ADD_KEY) {
                AddPageTile(stringResource(Res.string.editor_add_page), { if (enabled) onAddPage() })
            }
        }
    }
}

private const val ADD_KEY = "add"

/** Jarak antar-thumbnail: ruang nomor (6 dp) + jarak item (6 dp). */
private val SLOT_EXTRA = 12.dp

/** Kunci cache gambar: berubah setiap kali filter, rotasi, atau crop berubah (file ditulis ulang di path yang sama). */
internal fun Page.cacheKey(): String = "$filter|$rotation|$crop"
