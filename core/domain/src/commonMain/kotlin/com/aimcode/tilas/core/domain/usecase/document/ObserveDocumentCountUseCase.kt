package com.aimcode.tilas.core.domain.usecase.document

import com.aimcode.tilas.core.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow

public class ObserveDocumentCountUseCase(private val documents: DocumentRepository) {
    public operator fun invoke(): Flow<Int> = documents.observeDocumentCount()
}
