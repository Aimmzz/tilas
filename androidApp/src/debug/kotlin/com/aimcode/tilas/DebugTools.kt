package com.aimcode.tilas

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.FolderRepository
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.domain.usecase.card.AutoCropCardPagesUseCase
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.FolderColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import java.io.File

/**
 * Alat khusus build debug. Isi data contoh (folder + dokumen dengan halaman sintetis) untuk menguji layar tanpa
 * scanner (emulator, audit aksesibilitas):
 * ```
 * adb shell run-as com.aimcode.tilas touch files/seed_demo
 * ```
 * lalu buka ulang app. File penanda dihapus setelah dipakai.
 */
internal object DebugTools {
    private const val SEED_FLAG = "seed_demo"

    fun onAppStart(app: Application) {
        val flag = File(app.filesDir, SEED_FLAG)
        if (!flag.exists()) return
        flag.delete()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { seed(app) }
    }

    private suspend fun seed(app: Application) {
        val koin = GlobalContext.get()
        val folders = koin.get<FolderRepository>()
        val documents = koin.get<DocumentRepository>()
        val pages = koin.get<PageRepository>()
        val autoCrop = koin.get<AutoCropCardPagesUseCase>()
        val page = sampleImage(app, "page", 1240, 1754, Color.WHITE)
        val front = sampleImage(app, "card_front", 1600, 1009, Color.rgb(0x2E, 0x3F, 0xA3))
        val back = sampleImage(app, "card_back", 1600, 1009, Color.rgb(0xF5, 0xB0, 0x00))

        val folderIds = listOf(
            "Kantor" to FolderColor.PRIMARY,
            "KTP & Kartu" to FolderColor.TERTIARY,
            "Kuliah" to FolderColor.EMERALD,
            "Pribadi" to FolderColor.SECONDARY,
        ).map { (name, color) -> (folders.createFolder(name, color) as? Result.Success)?.data?.id }

        listOf(
            Triple("Scan 26 Nov 2026 16.33", DocumentType.DOCUMENT, 0),
            Triple("KTP Aim (depan-belakang)", DocumentType.CARD, 1),
            Triple("Transkrip nilai semester 7", DocumentType.DOCUMENT, 2),
            Triple("Kuitansi servis motor", DocumentType.IMAGE, 3),
            Triple("Surat lamaran kerja PT Contoh Sejahtera Abadi Makmur", DocumentType.DOCUMENT, 0),
            Triple("Diskon 50% struk belanja", DocumentType.IMAGE, -1),
        ).forEachIndexed { index, (title, type, folderIndex) ->
            val document = documents.createDocument(
                title = title,
                type = type,
                cardType = if (type == DocumentType.CARD) CardType.KTP else null,
                folderId = folderIds.getOrNull(folderIndex),
            )
            val id = (document as? Result.Success)?.data?.id ?: return@forEachIndexed
            // Dokumen terakhir sengaja kosong (uji tampilan tanpa halaman).
            val sources = when {
                type == DocumentType.CARD -> listOf(front, back)
                index == 0 -> List(3) { page }
                index < 5 -> listOf(page)
                else -> emptyList()
            }
            if (sources.isEmpty()) return@forEachIndexed
            val imported = pages.importPages(id, sources) as? Result.Success ?: return@forEachIndexed
            if (type == DocumentType.CARD) autoCrop(imported.data)
        }
    }

    /** Gambar polos dengan beberapa garis "teks" supaya filter dan crop terlihat. */
    private fun sampleImage(app: Application, name: String, width: Int, height: Int, color: Int): String {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(color)
        val paint = Paint().apply { this.color = Color.rgb(0x14, 0x1B, 0x3D) }
        val line = height / 24f
        for (row in 2 until 20 step 2) canvas.drawRect(width * 0.1f, row * line, width * (0.5f + row % 5 / 10f), row * line + line / 2, paint)
        val file = File(app.cacheDir, "seed_$name.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        bitmap.recycle()
        return Uri.fromFile(file).toString()
    }
}
