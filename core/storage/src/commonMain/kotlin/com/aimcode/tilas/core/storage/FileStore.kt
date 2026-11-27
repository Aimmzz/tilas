package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import okio.BufferedSink
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer
import okio.use

/** Folder dasar milik app: `filesDir` (permanen) dan `cacheDir` (boleh dihapus sistem). */
public data class StoragePaths(val filesDir: Path, val cacheDir: Path)

/** Sisa ruang (byte) di volume tempat [path] berada. */
public fun interface FreeSpaceProvider {
    public fun freeBytes(path: Path): Long
}

/**
 * Tata letak file di storage internal (SPEC §6):
 * ```
 * filesDir/documents/{documentId}/pages/{pageId}_orig.jpg
 * filesDir/documents/{documentId}/pages/{pageId}_proc.jpg
 * filesDir/documents/{documentId}/thumbs/{pageId}.jpg
 * cacheDir/exports/{namaFile}.pdf|jpg|png
 * ```
 * Semua fungsi melakukan I/O blocking: panggil dari `DispatcherProvider.io`.
 * Path halaman disimpan di database **relatif** terhadap `filesDir` ([toRelative] / [resolve]).
 */
public class FileStore(
    private val fileSystem: FileSystem,
    private val paths: StoragePaths,
    private val freeSpace: FreeSpaceProvider,
) {
    public val exportsDir: Path get() = paths.cacheDir / EXPORTS_DIR

    public fun documentDir(documentId: String): Path = paths.filesDir / DOCUMENTS_DIR / documentId

    public fun originalPagePath(documentId: String, pageId: String): Path =
        documentDir(documentId) / PAGES_DIR / "${pageId}_orig.jpg"

    public fun processedPagePath(documentId: String, pageId: String): Path =
        documentDir(documentId) / PAGES_DIR / "${pageId}_proc.jpg"

    public fun thumbnailPath(documentId: String, pageId: String): Path =
        documentDir(documentId) / THUMBS_DIR / "$pageId.jpg"

    public fun exportPath(fileName: String, extension: String): Path = exportsDir / "$fileName.$extension"

    /** Path di bawah `filesDir` menjadi string relatif (pemisah `/`). */
    public fun toRelative(path: Path): String = path.relativeTo(paths.filesDir).segments.joinToString("/")

    /** Kebalikan [toRelative]. */
    public fun resolve(relativePath: String): Path = paths.filesDir / relativePath.toPath()

    /** Buat folder `pages/` dan `thumbs/` dokumen kalau belum ada. */
    public fun prepareDocumentDirs(documentId: String) {
        fileSystem.createDirectories(documentDir(documentId) / PAGES_DIR)
        fileSystem.createDirectories(documentDir(documentId) / THUMBS_DIR)
    }

    public fun exists(path: Path): Boolean = fileSystem.exists(path)

    /** Buka [path] untuk ditulis (menimpa), folder induk dibuat kalau belum ada. Pemanggil wajib menutup sink. */
    public fun openSink(path: Path): BufferedSink {
        path.parent?.let(fileSystem::createDirectories)
        return fileSystem.sink(path).buffer()
    }

    /** Tulis [bytes] ke [path] (menimpa), folder induk dibuat kalau belum ada. */
    public fun writeBytes(path: Path, bytes: ByteArray) {
        openSink(path).use { it.write(bytes) }
    }

    /** Hapus satu file. Tidak error kalau sudah tidak ada. */
    public fun delete(path: Path) {
        fileSystem.delete(path, mustExist = false)
    }

    /** File sementara di samping [target], untuk ditulis lalu dipindah dengan [replaceWith]. */
    public fun tempPathFor(target: Path): Path = target.parent?.let { it / "${target.name}.tmp" } ?: "${target.name}.tmp".toPath()

    /** Pindahkan [temp] menimpa [target] secara atomik, jadi pembaca tidak pernah melihat file setengah jadi. */
    public fun replaceWith(temp: Path, target: Path) {
        fileSystem.atomicMove(temp, target)
    }

    /** Hapus folder `documents/{id}` beserta isinya. Idempoten. */
    public fun deleteDocument(documentId: String) {
        fileSystem.deleteRecursively(documentDir(documentId), mustExist = false)
    }

    /** Kosongkan `cacheDir/exports` (dipanggil saat app start). Idempoten. */
    public fun clearExports() {
        fileSystem.deleteRecursively(exportsDir, mustExist = false)
    }

    /** Cek sebelum menulis: kurang dari [MIN_FREE_BYTES] → [AppError.StorageFull]. */
    public fun ensureFreeSpace(): Result<Unit, AppError> =
        if (freeSpace.freeBytes(paths.filesDir) < MIN_FREE_BYTES) {
            Result.Failure(AppError.StorageFull)
        } else {
            Result.Success(Unit)
        }

    public companion object {
        public const val MIN_FREE_BYTES: Long = 50L * 1024 * 1024
        internal const val DOCUMENTS_DIR = "documents"
        internal const val PAGES_DIR = "pages"
        internal const val THUMBS_DIR = "thumbs"
        internal const val EXPORTS_DIR = "exports"
    }
}
