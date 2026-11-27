package com.aimcode.tilas.core.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aimcode.tilas.core.database.dao.DocumentDao
import com.aimcode.tilas.core.database.dao.FolderDao
import com.aimcode.tilas.core.database.dao.PageDao
import com.aimcode.tilas.core.database.dao.escapeLike
import com.aimcode.tilas.core.database.entity.DocumentEntity
import com.aimcode.tilas.core.database.entity.FolderEntity
import com.aimcode.tilas.core.database.entity.PageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class TilasDatabaseTest {

    private lateinit var db: TilasDatabase
    private lateinit var folders: FolderDao
    private lateinit var documents: DocumentDao
    private lateinit var pages: PageDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Driver & konteks query sama dengan produksi supaya PRAGMA foreign_keys ikut teruji.
        db = Room.inMemoryDatabaseBuilder<TilasDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        folders = db.folderDao()
        documents = db.documentDao()
        pages = db.pageDao()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun reorderRewritesIndicesInOneTransaction() = runTest {
        insertDocument("d1")
        insertPages("d1", "a", "b", "c")

        assertTrue(pages.reorder("d1", listOf("c", "a", "b")))

        val result = pages.getByDocument("d1")
        assertEquals(listOf("c", "a", "b"), result.map { it.id })
        assertEquals(listOf(0, 1, 2), result.map { it.pageIndex })
    }

    @Test
    fun reorderWithWrongIdsChangesNothing() = runTest {
        insertDocument("d1")
        insertPages("d1", "a", "b", "c")

        assertFalse(pages.reorder("d1", listOf("c", "a")))
        assertFalse(pages.reorder("d1", listOf("c", "a", "x")))

        assertEquals(listOf("a", "b", "c"), pages.getByDocument("d1").map { it.id })
    }

    @Test
    fun deletePageReindexesRemainingPages() = runTest {
        insertDocument("d1")
        insertPages("d1", "a", "b", "c")

        assertTrue(pages.deleteAndReindex("d1", "a"))

        val result = pages.getByDocument("d1")
        assertEquals(listOf("b", "c"), result.map { it.id })
        assertEquals(listOf(0, 1), result.map { it.pageIndex })
    }

    @Test
    fun deletingDocumentCascadesToPages() = runTest {
        insertDocument("d1")
        insertDocument("d2")
        insertPages("d1", "a", "b")
        insertPages("d2", "z")

        documents.delete("d1")

        assertTrue(pages.getByDocument("d1").isEmpty())
        assertNull(pages.getById("a"))
        assertEquals(listOf("z"), pages.getByDocument("d2").map { it.id })
    }

    @Test
    fun deletingFolderKeepsDocumentsWithoutFolder() = runTest {
        folders.insert(FolderEntity("f1", "Lamaran", "PRIMARY", createdAt = 1, sortOrder = 0))
        insertDocument("d1", folderId = "f1")

        folders.delete("f1")

        assertNull(documents.getById("d1")?.folderId)
    }

    @Test
    fun observeReturnsPageCountCoverAndFolderCounts() = runTest {
        folders.insert(FolderEntity("f1", "Lamaran", "PRIMARY", createdAt = 1, sortOrder = 0))
        insertDocument("d1", folderId = "f1")
        insertPages("d1", "a", "b")
        pages.reorder("d1", listOf("b", "a"))

        val doc = documents.observe(query = "", folderId = null, sortByName = false).first().single()
        assertEquals(2, doc.pageCount)
        assertEquals("thumbs/b.jpg", doc.coverThumbPath)
        assertEquals(1, folders.observeAll().first().single().documentCount)
    }

    @Test
    fun searchMatchesTitleOrFolderNameCaseInsensitive() = runTest {
        folders.insert(FolderEntity("f1", "Lamaran Kerja", "PRIMARY", createdAt = 1, sortOrder = 0))
        insertDocument("d1", title = "KTP Ibu")
        insertDocument("d2", title = "Ijazah", folderId = "f1")
        insertDocument("d3", title = "Diskon 50%")
        insertDocument("d4", title = "Diskon 500")

        suspend fun search(q: String) =
            documents.observe(escapeLike(q), folderId = null, sortByName = true).first().map { it.document.id }

        assertEquals(listOf("d1"), search("ktp"))
        assertEquals(listOf("d2"), search("LAMARAN"))
        assertEquals(listOf("d3"), search("50%"))
        // `_` di-escape: "p_i" tidak boleh cocok dengan "KTP Ibu" (tanpa escape, `_` = satu karakter apa saja).
        assertTrue(search("p_i").isEmpty())
        assertEquals(listOf("d3", "d4"), search("diskon"))
    }

    @Test
    fun folderFilterAndSortOrder() = runTest {
        folders.insert(FolderEntity("f1", "Kartu", "PRIMARY", createdAt = 1, sortOrder = 0))
        insertDocument("d1", title = "beta", folderId = "f1", updatedAt = 10)
        insertDocument("d2", title = "Alpha", folderId = "f1", updatedAt = 20)
        insertDocument("d3", title = "Gamma", updatedAt = 30)

        val byDate = documents.observe("", folderId = null, sortByName = false).first().map { it.document.id }
        val byName = documents.observe("", folderId = null, sortByName = true).first().map { it.document.id }
        val inFolder = documents.observe("", folderId = "f1", sortByName = false).first().map { it.document.id }

        assertEquals(listOf("d3", "d2", "d1"), byDate)
        assertEquals(listOf("d2", "d1", "d3"), byName)
        assertEquals(listOf("d2", "d1"), inFolder)
    }

    private suspend fun insertDocument(
        id: String,
        title: String = id,
        folderId: String? = null,
        updatedAt: Long = 1,
    ) = documents.insert(
        DocumentEntity(
            id = id,
            title = title,
            type = "DOCUMENT",
            cardType = null,
            folderId = folderId,
            createdAt = 1,
            updatedAt = updatedAt,
            lastExportPath = null,
        ),
    )

    private suspend fun insertPages(documentId: String, vararg ids: String) = pages.insert(
        ids.mapIndexed { index, id ->
            PageEntity(
                id = id,
                documentId = documentId,
                pageIndex = index,
                originalPath = "pages/${id}_orig.jpg",
                processedPath = "pages/${id}_proc.jpg",
                thumbPath = "thumbs/$id.jpg",
                filter = "ORIGINAL",
                rotation = 0,
                cropJson = null,
                widthPx = 100,
                heightPx = 141,
            )
        },
    )
}
