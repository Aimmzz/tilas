package com.aimcode.tilas.feature.editor.di

import com.aimcode.tilas.feature.editor.EditorViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val editorModule: Module = module {
    viewModel { (documentId: String) -> EditorViewModel(documentId, get(), get()) }
}
