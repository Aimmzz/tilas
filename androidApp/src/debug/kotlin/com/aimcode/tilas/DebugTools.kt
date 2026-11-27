package com.aimcode.tilas

import android.app.Application
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.domain.repository.FolderRepository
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
 * Alat khusus build debug. Isi data contoh (folder + dokumen tanpa halaman) untuk menguji Beranda sebelum scanner ada:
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
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { seed() }
    }

    private suspend fun seed() {
        val koin = GlobalContext.get()
        val folders = koin.get<FolderRepository>()
        val documents = koin.get<DocumentRepository>()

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
        ).forEach { (title, type, folderIndex) ->
            documents.createDocument(
                title = title,
                type = type,
                cardType = if (type == DocumentType.CARD) CardType.KTP else null,
                folderId = folderIds.getOrNull(folderIndex),
            )
        }
    }
}
