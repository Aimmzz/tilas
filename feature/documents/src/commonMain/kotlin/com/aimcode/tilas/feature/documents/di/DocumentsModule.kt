package com.aimcode.tilas.feature.documents.di

import com.aimcode.tilas.feature.documents.folders.FoldersViewModel
import com.aimcode.tilas.feature.documents.home.HomeViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val documentsModule: Module = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::FoldersViewModel)
}
