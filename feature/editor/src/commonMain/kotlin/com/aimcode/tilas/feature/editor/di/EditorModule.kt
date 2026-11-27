package com.aimcode.tilas.feature.editor.di

import com.aimcode.tilas.feature.editor.EditorViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val editorModule: Module = module {
    viewModel { (documentId: String, startPage: Int) ->
        EditorViewModel(
            documentId = documentId,
            startPage = startPage,
            observeDocument = get(),
            observePages = get(),
            renameDocument = get(),
            rotatePage = get(),
            setPageFilter = get(),
            applyFilterToAll = get(),
            cropPage = get(),
            deletePage = get(),
            reorderPages = get(),
        )
    }
}
