package com.aimcode.tilas.core.domain.usecase.page

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PageFilter
import com.aimcode.tilas.core.model.PointF

/** Putar 90° searah jarum jam. */
public class RotatePageUseCase(private val pages: PageRepository) {
    public suspend operator fun invoke(page: Page): Result<Page, AppError> =
        pages.applyEdits(page.copy(rotation = (page.rotation + QUARTER_TURN) % FULL_TURN))

    private companion object {
        const val QUARTER_TURN = 90
        const val FULL_TURN = 360
    }
}

public class SetPageFilterUseCase(private val pages: PageRepository) {
    public suspend operator fun invoke(page: Page, filter: PageFilter): Result<Page, AppError> =
        if (page.filter == filter) Result.Success(page) else pages.applyEdits(page.copy(filter = filter))
}

/**
 * Simpan area crop (relatif ke gambar asli). Quad yang menutup seluruh gambar disimpan sebagai `null`.
 * Titik dijepit ke 0..1.
 */
public class CropPageUseCase(private val pages: PageRepository) {
    public suspend operator fun invoke(page: Page, quad: CropQuad?): Result<Page, AppError> {
        val normalized = quad?.clamped()?.takeUnless { it == FULL_IMAGE }
        return if (normalized == page.crop) Result.Success(page) else pages.applyEdits(page.copy(crop = normalized))
    }

    public companion object {
        public val FULL_IMAGE: CropQuad = CropQuad(PointF(0f, 0f), PointF(1f, 0f), PointF(1f, 1f), PointF(0f, 1f))
    }
}

private fun CropQuad.clamped() = CropQuad(tl.clamped(), tr.clamped(), br.clamped(), bl.clamped())

private fun PointF.clamped() = PointF(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))

/**
 * Terapkan satu filter ke semua halaman dokumen, berurutan (satu halaman dalam satu waktu).
 * [onProgress] menerima (selesai, total). Berhenti di halaman pertama yang gagal.
 */
public class ApplyFilterToAllUseCase(private val pages: PageRepository) {
    public suspend operator fun invoke(
        documentId: String,
        filter: PageFilter,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): Result<Unit, AppError> {
        val all = when (val result = pages.getPages(documentId)) {
            is Result.Success -> result.data
            is Result.Failure -> return result
        }
        val pending = all.filter { it.filter != filter }
        pending.forEachIndexed { index, page ->
            onProgress(index, pending.size)
            val outcome = pages.applyEdits(page.copy(filter = filter))
            if (outcome is Result.Failure) return outcome
        }
        onProgress(pending.size, pending.size)
        return Result.Success(Unit)
    }
}
