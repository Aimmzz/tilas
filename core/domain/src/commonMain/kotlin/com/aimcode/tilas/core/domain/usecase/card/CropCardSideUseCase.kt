package com.aimcode.tilas.core.domain.usecase.card

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.CropQuad
import com.aimcode.tilas.core.model.Page
import com.aimcode.tilas.core.model.PointF

/**
 * Crop manual satu sisi kartu dengan bingkai rasio ID-1. Berbeda dari crop dokumen, bingkai seluas gambar tetap
 * disimpan (bukan `null`), karena `crop == null` pada kartu berarti "belum dipotong".
 */
public class CropCardSideUseCase(private val pages: PageRepository) {
    public suspend operator fun invoke(page: Page, quad: CropQuad): Result<Page, AppError> {
        val clamped = CropQuad(quad.tl.clamped(), quad.tr.clamped(), quad.br.clamped(), quad.bl.clamped())
        return if (clamped == page.crop) Result.Success(page) else pages.applyEdits(page.copy(crop = clamped))
    }
}

private fun PointF.clamped() = PointF(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
