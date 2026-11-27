package com.aimcode.tilas.core.storage.export

import okio.Path

/** Folder publik tujuan simpan (SPEC §7.5): PDF ke `Download/Tilas`, gambar ke `Pictures/Tilas`. */
public enum class SaveCollection { DOWNLOADS, PICTURES }

/**
 * Jembatan ke sistem untuk hasil export: simpan ke folder publik, bagikan, buka. Implementasi platform tidak butuh
 * Activity (pakai context aplikasi), jadi bisa dipanggil dari repository. Fungsi blocking: panggil dari IO.
 */
public interface ExportGateway {
    /** `true` kalau [save] butuh izin runtime yang belum diberikan (Android 8–9: `WRITE_EXTERNAL_STORAGE`). */
    public fun needsWritePermission(): Boolean

    /** Salin [files] ke [collection]. Mengembalikan URI tiap file tersimpan (bisa kosong kalau platform tidak memberi). */
    public fun save(files: List<Path>, mimeType: String, collection: SaveCollection): List<String>

    /** Buka share sheet sistem untuk [files] (satu atau banyak). */
    public fun share(files: List<Path>, mimeType: String)

    /** Buka [uri] di app lain. `false` kalau tidak ada app yang bisa membukanya. */
    public fun open(uri: String, mimeType: String): Boolean
}
