package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FileStoreTest {

    private val fs = FakeFileSystem()
    private val paths = StoragePaths(filesDir = "/app/files".toPath(), cacheDir = "/app/cache".toPath())
    private var free = 100L * 1024 * 1024
    private val store = FileStore(fs, paths) { free }

    @AfterTest
    fun tearDown() = fs.checkNoOpenFiles()

    @Test
    fun pathsFollowSpecLayout() {
        assertEquals("/app/files/documents/d1/pages/p1_orig.jpg".toPath(), store.originalPagePath("d1", "p1"))
        assertEquals("/app/files/documents/d1/pages/p1_proc.jpg".toPath(), store.processedPagePath("d1", "p1"))
        assertEquals("/app/files/documents/d1/thumbs/p1.jpg".toPath(), store.thumbnailPath("d1", "p1"))
        assertEquals("/app/cache/exports/Surat.pdf".toPath(), store.exportPath("Surat", "pdf"))
    }

    @Test
    fun relativePathRoundTrip() {
        val path = store.thumbnailPath("d1", "p1")
        val relative = store.toRelative(path)
        assertEquals("documents/d1/thumbs/p1.jpg", relative)
        assertEquals(path, store.resolve(relative))
    }

    @Test
    fun deleteDocumentRemovesFolderAndIsIdempotent() {
        store.prepareDocumentDirs("d1")
        fs.write(store.originalPagePath("d1", "p1")) { writeUtf8("jpg") }
        fs.write(store.thumbnailPath("d1", "p1")) { writeUtf8("jpg") }
        store.prepareDocumentDirs("d2")

        store.deleteDocument("d1")
        store.deleteDocument("d1")

        assertFalse(fs.exists(store.documentDir("d1")))
        assertTrue(fs.exists(store.documentDir("d2")))
    }

    @Test
    fun clearExportsEmptiesCacheExports() {
        fs.createDirectories(store.exportsDir)
        fs.write(store.exportPath("a", "pdf")) { writeUtf8("pdf") }
        fs.createDirectories(paths.cacheDir / "coil")

        store.clearExports()
        store.clearExports()

        assertFalse(fs.exists(store.exportsDir))
        assertTrue(fs.exists(paths.cacheDir / "coil"))
    }

    @Test
    fun ensureFreeSpaceFailsBelow50Mb() {
        free = FileStore.MIN_FREE_BYTES
        assertEquals(Result.Success(Unit), store.ensureFreeSpace())
        free = FileStore.MIN_FREE_BYTES - 1
        assertEquals(Result.Failure(AppError.StorageFull), store.ensureFreeSpace())
    }
}
