package com.aimcode.tilas.core.domain.usecase.page

import com.aimcode.tilas.core.domain.repository.PageRepository
import com.aimcode.tilas.core.model.Page
import kotlinx.coroutines.flow.Flow

/** Halaman dokumen, urut berdasarkan indeks. */
public class ObservePagesUseCase(private val pages: PageRepository) {
    public operator fun invoke(documentId: String): Flow<List<Page>> = pages.observePages(documentId)
}
