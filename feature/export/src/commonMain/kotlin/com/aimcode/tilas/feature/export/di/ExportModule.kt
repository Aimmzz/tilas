package com.aimcode.tilas.feature.export.di

import com.aimcode.tilas.feature.export.ExportViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val exportModule: Module = module {
    viewModelOf(::ExportViewModel)
}
