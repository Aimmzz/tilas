package com.aimcode.tilas.core.scanner

import androidx.compose.runtime.Composable
import com.aimcode.tilas.core.common.AppError

/** @param pageLimit 0 = tanpa batas. */
public data class ScanConfig(val pageLimit: Int, val allowGalleryImport: Boolean)

/**
 * Satu halaman hasil scan. [uri] bersifat sementara: salin ke storage app **segera**.
 * Ukuran 0 berarti tidak diketahui (dibaca saat disalin).
 */
public data class ScannedPage(val uri: String, val widthPx: Int = 0, val heightPx: Int = 0)

public sealed interface ScanResult {
    public data class Success(val pages: List<ScannedPage>) : ScanResult
    public data object Cancelled : ScanResult
    public data class Failed(val error: AppError) : ScanResult
}

public fun interface DocumentScannerLauncher {
    public fun launch(config: ScanConfig)
}

/** Peluncur scanner sistem (ML Kit di Android, VisionKit di iOS). Hasil dikirim ke [onResult] di main thread. */
@Composable
public expect fun rememberDocumentScanner(onResult: (ScanResult) -> Unit): DocumentScannerLauncher

public fun interface ImagePickerLauncher {
    /** @param maxItems jumlah maksimal gambar yang boleh dipilih (minimal 1). */
    public fun launch(maxItems: Int)
}

/**
 * Pemilih foto sistem tanpa izin penyimpanan (Photo Picker di Android). Dipakai kalau scanner tidak tersedia.
 * [onResult] menerima daftar URI (kosong kalau dibatalkan).
 */
@Composable
public expect fun rememberImagePicker(onResult: (List<String>) -> Unit): ImagePickerLauncher
