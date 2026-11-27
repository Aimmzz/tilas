package com.aimcode.tilas.shared.di

import com.aimcode.tilas.core.billing.di.billingModule
import com.aimcode.tilas.core.data.di.dataModule
import com.aimcode.tilas.core.data.di.watermarkFontModule
import com.aimcode.tilas.core.designsystem.theme.TilasFonts
import com.aimcode.tilas.core.domain.di.domainModule
import com.aimcode.tilas.core.domain.usecase.export.ClearTemporaryExportsUseCase
import com.aimcode.tilas.core.i18n.di.i18nModule
import com.aimcode.tilas.feature.documents.di.documentsModule
import com.aimcode.tilas.feature.editor.di.editorModule
import com.aimcode.tilas.feature.export.di.exportModule
import com.aimcode.tilas.feature.scan.di.scanModule
import com.aimcode.tilas.feature.settings.di.settingsModule
import com.aimcode.tilas.shared.AppViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

private val sharedModule: Module = module {
    viewModelOf(::AppViewModel)
}

/**
 * Merakit semua modul Koin lalu menjalankan tugas start app. Dipanggil sekali per proses dari
 * `TilasApplication` (Android) dan `MainViewController` (iOS). Platform wajib menyediakan `AppInfo`
 * dan `LicenseDataSource` lewat [appDeclaration].
 */
fun initKoin(appDeclaration: KoinAppDeclaration = {}): KoinApplication = startKoin {
    appDeclaration()
    modules(
        dataModule,
        watermarkFontModule(TilasFonts.watermarkFontUri()),
        domainModule,
        billingModule,
        i18nModule,
        documentsModule,
        scanModule,
        editorModule,
        exportModule,
        settingsModule,
        sharedModule,
    )
}.also { it.runStartupTasks() }

/** Hasil export sementara (`cacheDir/exports`) dari sesi sebelumnya dibersihkan sekali saat proses dimulai. */
private fun KoinApplication.runStartupTasks() {
    val clearExports = koin.get<ClearTemporaryExportsUseCase>()
    CoroutineScope(SupervisorJob() + Dispatchers.Default).launch { clearExports() }
}
