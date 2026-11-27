package com.aimcode.tilas.core.domain.usecase.document

import com.aimcode.tilas.core.common.AppError
import com.aimcode.tilas.core.common.FileNameFormatter
import com.aimcode.tilas.core.common.Result
import com.aimcode.tilas.core.common.map
import com.aimcode.tilas.core.domain.repository.DocumentRepository
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.CardType
import kotlinx.datetime.TimeZone
import kotlin.time.Clock

/**
 * Judul default dokumen baru, mis. `Scan 26 Nov 2026 16.33` atau `KTP 26 Nov 2026 16.33`, dijamin unik.
 * [language] adalah bahasa app yang sudah di-resolve (bukan [AppLanguage.SYSTEM]).
 */
public class GenerateDefaultTitleUseCase(
    private val documents: DocumentRepository,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) {
    public suspend operator fun invoke(language: AppLanguage, cardType: CardType? = null): Result<String, AppError> {
        val base = FileNameFormatter.defaultTitle(clock.now(), timeZone(), language, cardType)
        return documents.getAllTitles().map { titles -> FileNameFormatter.uniqueName(base, titles) }
    }
}
