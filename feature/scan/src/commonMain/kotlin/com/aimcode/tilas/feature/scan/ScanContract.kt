package com.aimcode.tilas.feature.scan

import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.scanner.ScanConfig
import com.aimcode.tilas.core.scanner.ScanResult

data class ScanUiState(
    /** Sheet "Mau scan apa?" sedang tampil. */
    val sheetVisible: Boolean = false,
    val mode: DocumentType = DocumentType.DOCUMENT,
    val cardType: CardType = CardType.KTP,
    /** Hasil scan sedang disalin ke storage app. */
    val isImporting: Boolean = false,
    val dialog: ScanDialog? = null,
)

sealed interface ScanDialog {
    /** Scanner tidak bisa dibuka. Tawarkan Photo Picker. */
    data object ScannerUnavailable : ScanDialog
    data object StorageFull : ScanDialog
    data object ImportFailed : ScanDialog
}

sealed interface ScanAction {
    /** @param folderId folder tujuan dokumen baru (filter yang sedang aktif di Beranda). */
    data class Open(val folderId: String?) : ScanAction

    /** Tambah halaman ke dokumen yang sudah ada: scanner langsung dibuka tanpa sheet mode. */
    /** @param maxPages batas halaman scanner, `0` = tanpa batas (mis. `1` untuk sisi belakang kartu). */
    data class AddPages(val documentId: String, val maxPages: Int = 0) : ScanAction

    /** Scan ulang satu halaman: scanner dibatasi 1 halaman, hasilnya menggantikan halaman itu. */
    data class RescanPage(val documentId: String, val pageId: String) : ScanAction
    data object DismissSheet : ScanAction
    data class SelectMode(val mode: DocumentType) : ScanAction
    data class SelectCardType(val cardType: CardType) : ScanAction
    data object StartScan : ScanAction
    data class ScannerFinished(val result: ScanResult) : ScanAction
    data object PickFromGallery : ScanAction
    data class GalleryPicked(val uris: List<String>) : ScanAction
    data object DismissDialog : ScanAction
}

sealed interface ScanEffect {
    data class LaunchScanner(val config: ScanConfig) : ScanEffect
    data class LaunchPicker(val maxItems: Int) : ScanEffect
    data class DocumentCreated(val documentId: String, val type: DocumentType) : ScanEffect
}
