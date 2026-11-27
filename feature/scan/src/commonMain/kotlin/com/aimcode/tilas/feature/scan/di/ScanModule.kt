package com.aimcode.tilas.feature.scan.di

import com.aimcode.tilas.feature.scan.ScanViewModel
import com.aimcode.tilas.feature.scan.card.CardResultViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val scanModule: Module = module {
    viewModelOf(::ScanViewModel)
    viewModel { (documentId: String) -> CardResultViewModel(documentId, get(), get(), get()) }
}
