package com.aimcode.tilas.feature.documents.folders

import app.cash.turbine.test
import com.aimcode.tilas.core.domain.usecase.folder.CreateFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.DeleteFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.ObserveFoldersUseCase
import com.aimcode.tilas.core.domain.usecase.folder.RenameFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.SetFolderColorUseCase
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.feature.documents.FakeFolderRepository
import com.aimcode.tilas.feature.documents.T0
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class FoldersViewModelTest {

    private val repository = FakeFolderRepository()
    private val kantor = Folder("f1", "Kantor", FolderColor.PRIMARY, T0, documentCount = 2)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository.folders.value = listOf(kantor)
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): FoldersViewModel {
        val vm = FoldersViewModel(
            observeFolders = ObserveFoldersUseCase(repository),
            createFolder = CreateFolderUseCase(repository),
            renameFolder = RenameFolderUseCase(repository),
            setFolderColor = SetFolderColorUseCase(repository),
            deleteFolder = DeleteFolderUseCase(repository),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        return vm
    }

    @Test
    fun createRenameRecolorDelete() = runTest {
        val vm = viewModel()

        vm.onAction(FoldersAction.StartCreate)
        vm.onAction(FoldersAction.NameChange("Kuliah"))
        vm.onAction(FoldersAction.ColorChange(FolderColor.EMERALD))
        vm.onAction(FoldersAction.ConfirmDialog)
        assertEquals(listOf("Kantor", "Kuliah"), vm.state.value.folders.map { it.name })
        assertEquals(FolderColor.EMERALD, vm.state.value.folders.last().color)

        vm.onAction(FoldersAction.ShowOptions(kantor))
        vm.onAction(FoldersAction.StartRename)
        assertNull(vm.state.value.optionsFor)
        vm.onAction(FoldersAction.NameChange("Kerja "))
        vm.onAction(FoldersAction.ConfirmDialog)
        assertEquals("Kerja", vm.state.value.folders.first().name)

        vm.onAction(FoldersAction.ShowOptions(kantor))
        vm.onAction(FoldersAction.StartChangeColor)
        vm.onAction(FoldersAction.ColorChange(FolderColor.TERTIARY))
        vm.onAction(FoldersAction.ConfirmDialog)
        assertEquals(FolderColor.TERTIARY, vm.state.value.folders.first().color)

        vm.onAction(FoldersAction.ShowOptions(kantor))
        vm.onAction(FoldersAction.StartDelete)
        vm.onAction(FoldersAction.ConfirmDialog)
        assertEquals(listOf("Kuliah"), vm.state.value.folders.map { it.name })
        assertNull(vm.state.value.dialog)
    }

    @Test
    fun blankNameIsRejected() = runTest {
        val vm = viewModel()
        vm.onAction(FoldersAction.StartCreate)
        vm.onAction(FoldersAction.NameChange("   "))
        vm.onAction(FoldersAction.ConfirmDialog)
        assertEquals(1, vm.state.value.folders.size)
        assertEquals(FoldersDialog.Create(name = "   "), vm.state.value.dialog)
    }

    @Test
    fun openFolderEmitsEffect() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onAction(FoldersAction.OpenFolder(kantor))
            assertEquals(FoldersEffect.OpenFolder("f1"), awaitItem())
        }
    }
}
