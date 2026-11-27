package com.aimcode.tilas.feature.export

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.FileNameFormatter
import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.ExportFormat
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.SaveLocation
import com.aimcode.tilas.core.model.UserSettings
import com.aimcode.tilas.core.model.WatermarkStyle

/**
 * Sheet "Simpan & bagikan" (SPEC §7.5). [watermarkEnabled] selalu `false` setiap sheet dibuka; teks, opacity, dan
 * gaya diisi dari export terakhir.
 */
data class ExportUiState(
    val visible: Boolean = false,
    val documentId: String? = null,
    val documentType: DocumentType = DocumentType.DOCUMENT,
    val fileName: String = "",
    val format: ExportFormat = ExportFormat.PDF,
    val paper: PaperSize = PaperSize.A4,
    /** Tata letak lembar kartu; `null` = bukan kartu (pilihan kertas ditampilkan). */
    val cardLayout: CardLayout? = null,
    val quality: Quality = Quality.MEDIUM,
    val watermarkEnabled: Boolean = false,
    val watermarkText: String = "",
    val watermarkOpacity: Float = UserSettings.DEFAULT_WATERMARK_OPACITY,
    val watermarkStyle: WatermarkStyle = WatermarkStyle.DIAGONAL_CENTER,
    val folderId: String? = null,
    val folders: List<Folder> = emptyList(),
    /** Perkiraan ukuran per preset untuk [format]; kosong selama dihitung atau kalau gagal. */
    val estimates: Map<Quality, Long> = emptyMap(),
    val estimating: Boolean = false,
    val folderPickerVisible: Boolean = false,
    /** Sedang membuat/menyimpan/membagikan file: tampilkan dialog progres, kunci tombol. */
    val working: Boolean = false,
) {
    val fileNameValid: Boolean get() = FileNameFormatter.sanitize(fileName).isNotEmpty()
    val watermarkValid: Boolean get() = !watermarkEnabled || watermarkText.isNotBlank()
    val canSubmit: Boolean get() = visible && !working && fileNameValid && watermarkValid
    val folder: Folder? get() = folders.firstOrNull { it.id == folderId }
}

sealed interface ExportAction {
    /** @param cardLayout tata letak dari layar hasil kartu; `null` = pakai default dokumen. */
    data class Open(val documentId: String, val cardLayout: CardLayout? = null) : ExportAction

    /** "Bagikan" dari menu dokumen: langsung bagikan dengan pengaturan awal, tanpa sheet. */
    data class QuickShare(val documentId: String) : ExportAction
    data object Dismiss : ExportAction
    data class FileNameChange(val text: String) : ExportAction
    data class SelectFormat(val format: ExportFormat) : ExportAction
    data class SelectPaper(val paper: PaperSize) : ExportAction
    data class SelectCardLayout(val layout: CardLayout) : ExportAction
    data class SelectQuality(val quality: Quality) : ExportAction
    data class SetWatermarkEnabled(val enabled: Boolean) : ExportAction
    data class WatermarkTextChange(val text: String) : ExportAction
    data class WatermarkOpacityChange(val opacity: Float) : ExportAction
    data class SelectWatermarkStyle(val style: WatermarkStyle) : ExportAction
    data object OpenFolderPicker : ExportAction
    data class SelectFolder(val folderId: String?) : ExportAction
    data object DismissFolderPicker : ExportAction
    data object Save : ExportAction
    data object Share : ExportAction
    data class StoragePermissionResult(val granted: Boolean) : ExportAction
    data object OpenSaved : ExportAction
}

sealed interface ExportEffect {
    /** Android 8–9: minta izin tulis, lalu kirim [ExportAction.StoragePermissionResult]. */
    data object RequestStoragePermission : ExportEffect
    data class Saved(val location: SaveLocation) : ExportEffect
    data class Failed(val error: AppError) : ExportEffect
}
