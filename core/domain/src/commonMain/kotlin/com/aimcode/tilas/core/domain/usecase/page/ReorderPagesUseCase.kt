package com.aimcode.tilas.core.domain.usecase.page

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.domain.repository.PageRepository

public class ReorderPagesUseCase(private val pages: PageRepository) {
    public suspend operator fun invoke(documentId: String, orderedPageIds: List<String>): Result<Unit, AppError> =
        pages.reorderPages(documentId, orderedPageIds)
}
