package com.aimcode.tilas.core.domain.usecase.card

import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.common.card.IdCard
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.Page

/**
 * Crop otomatis sisi kartu yang baru di-scan (SPEC §7.6): kalau rasio gambar dalam toleransi ID-1, potong tengah ke
 * rasio tepat; gambar proses dibuat ulang berukuran 1012 × 638 px. Halaman di luar toleransi dibiarkan tanpa crop
 * (`crop == null`) dan layar hasil kartu meminta crop manual.
 *
 * Tidak pernah gagal: kalau satu halaman gagal diproses, halaman itu tetap ada tanpa crop.
 * @return halaman dengan data terbaru, urutan sama dengan [pages].
 */
public class AutoCropCardPagesUseCase(private val pageRepository: PageRepository) {
    public suspend operator fun invoke(pages: List<Page>): List<Page> = pages.map { page ->
        if (page.crop != null) return@map page
        val quad = IdCard.autoCrop(page.widthPx, page.heightPx) ?: return@map page
        when (val result = pageRepository.applyEdits(page.copy(crop = quad))) {
            is Result.Success -> result.data
            is Result.Failure -> page
        }
    }
}
