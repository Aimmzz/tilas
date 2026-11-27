package com.aimcode.tilas.core.data.mapper

import com.aimcode.tilas.core.database.entity.PageEntity
import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF
import com.aimcode.tilas.core.storage.FileStore
import com.aimcode.tilas.core.storage.StoragePaths
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MappersTest {

    private val store = FileStore(
        FakeFileSystem(),
        StoragePaths(filesDir = "/app/files".toPath(), cacheDir = "/app/cache".toPath()),
    ) { Long.MAX_VALUE }

    private val crop = CropQuad(PointF(0.1f, 0.05f), PointF(0.9f, 0.04f), PointF(0.95f, 0.97f), PointF(0.02f, 0.99f))

    private val page = Page(
        id = "p1",
        documentId = "d1",
        index = 2,
        originalPath = store.originalPagePath("d1", "p1").toString(),
        processedPath = store.processedPagePath("d1", "p1").toString(),
        thumbPath = store.thumbnailPath("d1", "p1").toString(),
        filter = PageFilter.BLACK_WHITE,
        rotation = 90,
        crop = crop,
        widthPx = 2480,
        heightPx = 3508,
    )

    @Test
    fun pageRoundTripStoresRelativePaths() {
        val entity = page.toEntity(store)
        assertEquals("documents/d1/pages/p1_orig.jpg", entity.originalPath)
        assertEquals("documents/d1/thumbs/p1.jpg", entity.thumbPath)
        assertEquals("BLACK_WHITE", entity.filter)
        assertEquals(page, entity.toModel(store))
    }

    @Test
    fun pageWithoutCrop() {
        val entity = page.copy(crop = null).toEntity(store)
        assertNull(entity.cropJson)
        assertNull(entity.toModel(store).crop)
    }

    @Test
    fun brokenCropJsonAndUnknownEnumFallBack() {
        val entity = PageEntity(
            id = "p1", documentId = "d1", pageIndex = 0,
            originalPath = "a.jpg", processedPath = "b.jpg", thumbPath = "c.jpg",
            filter = "SEPIA", rotation = 0, cropJson = "{not json", widthPx = 1, heightPx = 1,
        )
        val model = entity.toModel(store)
        assertNull(model.crop)
        assertEquals(PageFilter.ORIGINAL, model.filter)
    }

    @Test
    fun enumOrDefaultHandlesNull() {
        assertEquals(DocumentType.DOCUMENT, enumOrDefault(null, DocumentType.DOCUMENT))
        assertEquals(DocumentType.CARD, enumOrDefault("CARD", DocumentType.DOCUMENT))
    }
}
