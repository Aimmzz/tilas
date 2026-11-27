package com.aimcode.tilas.core.domain.di

import com.aimcode.tilas.core.domain.usecase.about.GetOpenSourceLibrariesUseCase
import com.aimcode.tilas.core.domain.usecase.card.AutoCropCardPagesUseCase
import com.aimcode.tilas.core.domain.usecase.card.CropCardSideUseCase
import com.aimcode.tilas.core.domain.usecase.document.DeleteDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.GenerateDefaultTitleUseCase
import com.aimcode.tilas.core.domain.usecase.document.MoveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentCountUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentsUseCase
import com.aimcode.tilas.core.domain.usecase.document.RenameDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.ClearTemporaryExportsUseCase
import com.aimcode.tilas.core.domain.usecase.export.EstimateExportSizeUseCase
import com.aimcode.tilas.core.domain.usecase.export.ExportDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.OpenSavedExportUseCase
import com.aimcode.tilas.core.domain.usecase.export.SaveExportUseCase
import com.aimcode.tilas.core.domain.usecase.export.ShareDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.export.ShareExportUseCase
import com.aimcode.tilas.core.domain.usecase.folder.CreateFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.DeleteFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.ObserveFoldersUseCase
import com.aimcode.tilas.core.domain.usecase.folder.RenameFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.SetFolderColorUseCase
import com.aimcode.tilas.core.domain.usecase.page.AddPagesUseCase
import com.aimcode.tilas.core.domain.usecase.page.ApplyFilterToAllUseCase
import com.aimcode.tilas.core.domain.usecase.page.CropPageUseCase
import com.aimcode.tilas.core.domain.usecase.page.DeletePageUseCase
import com.aimcode.tilas.core.domain.usecase.page.ReplacePageUseCase
import com.aimcode.tilas.core.domain.usecase.page.RotatePageUseCase
import com.aimcode.tilas.core.domain.usecase.page.SetPageFilterUseCase
import com.aimcode.tilas.core.domain.usecase.page.ObservePagesUseCase
import com.aimcode.tilas.core.domain.usecase.page.ReorderPagesUseCase
import com.aimcode.tilas.core.domain.usecase.scan.CreateDocumentFromScanUseCase
import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetAppLanguageUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDefaultPaperUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDefaultQualityUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetDynamicColorUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetSortOrderUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetThemeModeUseCase
import kotlinx.datetime.TimeZone
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

public val domainModule: Module = module {
    factoryOf(::ObserveSettingsUseCase)
    factoryOf(::SetThemeModeUseCase)
    factoryOf(::SetDynamicColorUseCase)
    factoryOf(::SetAppLanguageUseCase)
    factoryOf(::SetDefaultPaperUseCase)
    factoryOf(::SetDefaultQualityUseCase)
    factoryOf(::SetSortOrderUseCase)
    factoryOf(::GetOpenSourceLibrariesUseCase)

    factoryOf(::ObserveDocumentsUseCase)
    factoryOf(::ObserveDocumentCountUseCase)
    factoryOf(::ObserveDocumentUseCase)
    factoryOf(::RenameDocumentUseCase)
    factoryOf(::MoveDocumentUseCase)
    factoryOf(::DeleteDocumentUseCase)
    // Zona waktu dibaca saat dipakai: pengguna bisa pindah zona waktu selagi app berjalan.
    factory { GenerateDefaultTitleUseCase(documents = get(), clock = get(), timeZone = { TimeZone.currentSystemDefault() }) }

    factoryOf(::ObserveFoldersUseCase)
    factoryOf(::CreateFolderUseCase)
    factoryOf(::RenameFolderUseCase)
    factoryOf(::SetFolderColorUseCase)
    factoryOf(::DeleteFolderUseCase)

    factoryOf(::CreateDocumentFromScanUseCase)
    factoryOf(::ObservePagesUseCase)
    factoryOf(::AddPagesUseCase)
    factoryOf(::AutoCropCardPagesUseCase)
    factoryOf(::CropCardSideUseCase)
    factoryOf(::ReplacePageUseCase)
    factoryOf(::RotatePageUseCase)
    factoryOf(::SetPageFilterUseCase)
    factoryOf(::CropPageUseCase)
    factoryOf(::ApplyFilterToAllUseCase)
    factoryOf(::DeletePageUseCase)
    factoryOf(::ReorderPagesUseCase)
    factoryOf(::ClearTemporaryExportsUseCase)
    factoryOf(::EstimateExportSizeUseCase)
    factoryOf(::ExportDocumentUseCase)
    factoryOf(::SaveExportUseCase)
    factoryOf(::ShareExportUseCase)
    factoryOf(::OpenSavedExportUseCase)
    factoryOf(::ShareDocumentUseCase)
}
