package com.aimcode.tilas.core.storage

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.aimcode.tilas.core.storage.export.ExportGateway
import com.aimcode.tilas.core.storage.export.SaveCollection
import okio.Path
import java.io.File
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * - API 29+: `MediaStore` dengan `RELATIVE_PATH` (tanpa izin).
 * - API 26–28: tulis langsung ke folder publik dengan `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion=28`), lalu daftarkan
 *   ke MediaStore lewat media scanner.
 * - Bagikan: `FileProvider` atas `cacheDir/exports` (authority `{applicationId}.fileprovider`).
 */
internal class AndroidExportGateway(private val context: Context) : ExportGateway {

    override fun needsWritePermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED

    override fun save(files: List<Path>, mimeType: String, collection: SaveCollection): List<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            files.map { saveWithMediaStore(it.toFile(), mimeType, collection).toString() }
        } else {
            saveLegacy(files.map { it.toFile() }, mimeType, collection)
        }

    override fun share(files: List<Path>, mimeType: String) {
        require(files.isNotEmpty()) { "Nothing to share" }
        val authority = "${context.packageName}$AUTHORITY_SUFFIX"
        val uris = files.map { FileProvider.getUriForFile(context, authority, it.toFile()) }
        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris.first())
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        }
        intent.type = mimeType
        // ClipData supaya izin baca ikut diberikan ke app tujuan, termasuk untuk banyak file.
        intent.clipData = ClipData.newUri(context.contentResolver, files.first().name, uris.first()).apply {
            uris.drop(1).forEach { addItem(ClipData.Item(it)) }
        }
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val chooser = Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    override fun open(uri: String, mimeType: String): Boolean {
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(Uri.parse(uri), mimeType)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveWithMediaStore(file: File, mimeType: String, collection: SaveCollection): Uri {
        val resolver = context.contentResolver
        val (contentUri, directory) = when (collection) {
            SaveCollection.DOWNLOADS -> MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY) to Environment.DIRECTORY_DOWNLOADS
            SaveCollection.PICTURES -> MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY) to Environment.DIRECTORY_PICTURES
        }
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "$directory/$APP_FOLDER")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(contentUri, values) ?: throw IOException("MediaStore insert failed for ${file.name}")
        try {
            val output = resolver.openOutputStream(uri) ?: throw IOException("Cannot open $uri")
            output.use { stream -> file.inputStream().use { it.copyTo(stream) } }
            resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
            return uri
        } catch (e: IOException) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    @Suppress("DEPRECATION") // Jalur resmi untuk API 26–28; di API 29+ dipakai MediaStore.
    private fun saveLegacy(files: List<File>, mimeType: String, collection: SaveCollection): List<String> {
        val type = if (collection == SaveCollection.DOWNLOADS) Environment.DIRECTORY_DOWNLOADS else Environment.DIRECTORY_PICTURES
        val directory = File(Environment.getExternalStoragePublicDirectory(type), APP_FOLDER)
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Cannot create $directory")
        val saved = files.map { source -> uniqueFile(directory, source.name).also { source.copyTo(it) } }
        return scan(saved, mimeType)
    }

    /** Daftarkan file ke MediaStore dan tunggu URI-nya (maksimal [SCAN_TIMEOUT_SECONDS] detik). */
    private fun scan(files: List<File>, mimeType: String): List<String> {
        val uris = arrayOfNulls<String>(files.size)
        val latch = CountDownLatch(files.size)
        MediaScannerConnection.scanFile(context, files.map { it.absolutePath }.toTypedArray(), Array(files.size) { mimeType }) { path, uri ->
            val index = files.indexOfFirst { it.absolutePath == path }
            if (index >= 0) uris[index] = uri?.toString()
            latch.countDown()
        }
        latch.await(SCAN_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        return uris.filterNotNull()
    }

    /** `Nama.pdf` → `Nama (1).pdf` dan seterusnya kalau sudah ada. */
    private fun uniqueFile(directory: File, name: String): File {
        val candidate = File(directory, name)
        if (!candidate.exists()) return candidate
        val base = name.substringBeforeLast('.')
        val extension = name.substringAfterLast('.', "")
        val suffix = if (extension.isEmpty()) "" else ".$extension"
        return generateSequence(1) { it + 1 }.map { File(directory, "$base ($it)$suffix") }.first { !it.exists() }
    }

    private companion object {
        const val APP_FOLDER = "Tilas"
        const val AUTHORITY_SUFFIX = ".fileprovider"
        const val SCAN_TIMEOUT_SECONDS = 5L
    }
}
