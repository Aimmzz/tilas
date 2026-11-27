package com.aimcode.tilas.feature.documents.home

import app.cash.turbine.test
import com.aimcode.tilas.core.domain.usecase.document.DeleteDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.MoveDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentCountUseCase
import com.aimcode.tilas.core.domain.usecase.document.ObserveDocumentsUseCase
import com.aimcode.tilas.core.domain.usecase.document.RenameDocumentUseCase
import com.aimcode.tilas.core.domain.usecase.folder.CreateFolderUseCase
import com.aimcode.tilas.core.domain.usecase.folder.ObserveFoldersUseCase
import com.aimcode.tilas.core.domain.usecase.settings.ObserveSettingsUseCase
import com.aimcode.tilas.core.domain.usecase.settings.SetSortOrderUseCase
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.core.model.FolderColor
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.feature.documents.FakeDocumentRepository
import com.aimcode.tilas.feature.documents.FakeFolderRepository
import com.aimcode.tilas.feature.documents.FakeSettingsRepository
import com.aimcode.tilas.feature.documents.T0
import com.aimcode.tilas.feature.documents.doc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val folders = FakeFolderRepository()
    private val documents = FakeDocumentRepository(folders)
    private val settings = FakeSettingsRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        folders.folders.value = listOf(
            Folder("f1", "Lamaran Kerja", FolderColor.PRIMARY, T0, documentCount = 1),
            Folder("f2", "Kuliah", FolderColor.EMERALD, T0, documentCount = 1),
        )
        documents.documents.value = listOf(
            doc("d1", "KTP Ibu", updatedAtSec = 10),
            doc("d2", "Ijazah", folderId = "f1", updatedAtSec = 30),
            doc("d3", "Transkrip", folderId = "f2", updatedAtSec = 20),
        )
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): HomeViewModel {
        val vm = HomeViewModel(
            observeDocuments = ObserveDocumentsUseCase(documents),
            observeDocumentCount = ObserveDocumentCountUseCase(documents),
            observeFolders = ObserveFoldersUseCase(folders),
            observeSettings = ObserveSettingsUseCase(settings),
            setSortOrder = SetSortOrderUseCase(settings),
            renameDocument = RenameDocumentUseCase(documents),
            moveDocument = MoveDocumentUseCase(documents),
            deleteDocument = DeleteDocumentUseCase(documents),
            createFolder = CreateFolderUseCase(folders),
        )
        // state memakai WhileSubscribed: butuh pengamat aktif.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        return vm
    }

    private val HomeViewModel.ids get() = state.value.documents.map { it.id }

    @Test
    fun showsAllDocumentsNewestFirst() = runTest {
        val vm = viewModel()
        val state = vm.state.value
        assertFalse(state.isLoading)
        assertEquals(3, state.totalCount)
        assertEquals(listOf("d2", "d3", "d1"), vm.ids)
        assertEquals(2, state.folders.size)
    }

    @Test
    fun searchIsDebounced250ms() = runTest {
        val vm = viewModel()
        val queriesBefore = documents.queries.size

        vm.onAction(HomeAction.QueryChange("k"))
        vm.onAction(HomeAction.QueryChange("kt"))
        vm.onAction(HomeAction.QueryChange("ktp"))
        assertEquals("ktp", vm.state.value.query) // teks langsung tampil
        assertEquals(listOf("d2", "d3", "d1"), vm.ids) // daftar belum berubah

        advanceTimeBy(HomeViewModel.SEARCH_DEBOUNCE_MS - 1)
        assertEquals(listOf("d2", "d3", "d1"), vm.ids)

        advanceTimeBy(2)
        assertEquals(listOf("d1"), vm.ids)
        // Ketikan cepat hanya memicu satu query ke repository.
        assertEquals(listOf("ktp"), documents.queries.drop(queriesBefore))
    }

    @Test
    fun clearingSearchAppliesImmediately() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.QueryChange("ktp"))
        advanceTimeBy(HomeViewModel.SEARCH_DEBOUNCE_MS + 1)
        assertEquals(listOf("d1"), vm.ids)

        vm.onAction(HomeAction.QueryChange(""))
        assertEquals(listOf("d2", "d3", "d1"), vm.ids)
    }

    @Test
    fun searchMatchesFolderNameAndTrimsSpaces() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.QueryChange("  lamaran "))
        advanceTimeBy(HomeViewModel.SEARCH_DEBOUNCE_MS + 1)
        assertEquals(listOf("d2"), vm.ids)
        assertTrue(vm.state.value.isFiltering)
    }

    @Test
    fun folderFilterAndAll() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.SelectFolder("f2"))
        assertEquals("f2", vm.state.value.selectedFolderId)
        assertEquals(listOf("d3"), vm.ids)
        assertEquals(3, vm.state.value.totalCount) // total tidak ikut filter

        vm.onAction(HomeAction.SelectFolder(null))
        assertEquals(listOf("d2", "d3", "d1"), vm.ids)
    }

    @Test
    fun searchAndFolderFilterCombine() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.SelectFolder("f1"))
        vm.onAction(HomeAction.QueryChange("transkrip"))
        advanceTimeBy(HomeViewModel.SEARCH_DEBOUNCE_MS + 1)
        assertTrue(vm.ids.isEmpty())
    }

    @Test
    fun scanTargetsSelectedFolderAndCardOpensDocument() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.SelectFolder("f2"))
        vm.effects.test {
            vm.onAction(HomeAction.StartScan)
            assertEquals(HomeEffect.StartScan("f2"), awaitItem())
            val document = vm.state.value.documents.first()
            vm.onAction(HomeAction.OpenDocument(document))
            assertEquals(HomeEffect.OpenDocument(document.id, document.type), awaitItem())
        }
    }

    @Test
    fun deletedFolderResetsFilterToAll() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.SelectFolder("f2"))
        folders.folders.value = folders.folders.value.filterNot { it.id == "f2" }
        assertNull(vm.state.value.selectedFolderId)
        assertEquals(3, vm.ids.size)
    }

    @Test
    fun toggleSortIsPersistedAndReorders() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.ToggleSort)
        assertEquals(SortOrder.NAME_ASC, settings.settings.value.sortOrder)
        assertEquals(SortOrder.NAME_ASC, vm.state.value.sortOrder)
        assertEquals(listOf("d2", "d1", "d3"), vm.ids)

        vm.onAction(HomeAction.ToggleSort)
        assertEquals(SortOrder.DATE_DESC, vm.state.value.sortOrder)
    }

    @Test
    fun renameSanitizesTitleAndIgnoresBlank() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.ShowOptions(documents.documents.value.first()))
        vm.onAction(HomeAction.StartRename)
        assertIs<HomeDialog.Rename>(vm.state.value.dialog)
        assertNull(vm.state.value.sheet)

        vm.onAction(HomeAction.RenameTextChange("  /:  "))
        vm.onAction(HomeAction.ConfirmDialog)
        assertIs<HomeDialog.Rename>(vm.state.value.dialog) // nama kosong ditolak, dialog tetap terbuka

        vm.onAction(HomeAction.RenameTextChange("KTP: Ibu "))
        vm.onAction(HomeAction.ConfirmDialog)
        assertNull(vm.state.value.dialog)
        assertEquals("KTP Ibu", documents.documents.value.first { it.id == "d1" }.title)
    }

    @Test
    fun moveDocumentToFolder() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.ShowOptions(documents.documents.value.first()))
        vm.onAction(HomeAction.StartMove)
        assertIs<HomeSheet.MoveToFolder>(vm.state.value.sheet)

        vm.onAction(HomeAction.MoveTo("f2"))
        assertNull(vm.state.value.sheet)
        assertEquals("f2", documents.documents.value.first { it.id == "d1" }.folderId)
    }

    @Test
    fun deleteNeedsConfirmation() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.ShowOptions(documents.documents.value.first()))
        vm.onAction(HomeAction.StartDelete)
        assertEquals(3, documents.documents.value.size)

        vm.onAction(HomeAction.DismissDialog)
        assertEquals(3, documents.documents.value.size)

        vm.onAction(HomeAction.ShowOptions(documents.documents.value.first()))
        vm.onAction(HomeAction.StartDelete)
        vm.onAction(HomeAction.ConfirmDialog)
        assertEquals(listOf("d2", "d3"), documents.documents.value.map { it.id })
        assertEquals(2, vm.state.value.totalCount)
    }

    @Test
    fun createFolderSelectsIt() = runTest {
        val vm = viewModel()
        vm.onAction(HomeAction.StartCreateFolder)
        vm.onAction(HomeAction.ConfirmDialog) // nama kosong: tidak dibuat
        assertEquals(2, vm.state.value.folders.size)

        vm.onAction(HomeAction.FolderNameChange(" Pribadi "))
        vm.onAction(HomeAction.FolderColorChange(FolderColor.SECONDARY))
        vm.onAction(HomeAction.ConfirmDialog)

        val created = vm.state.value.folders.last()
        assertEquals("Pribadi", created.name)
        assertEquals(FolderColor.SECONDARY, created.color)
        assertEquals(created.id, vm.state.value.selectedFolderId)
    }

    @Test
    fun failureShowsError() = runTest {
        val vm = viewModel()
        documents.fail = true
        vm.effects.test {
            vm.onAction(HomeAction.ShowOptions(documents.documents.value.first()))
            vm.onAction(HomeAction.StartDelete)
            vm.onAction(HomeAction.ConfirmDialog)
            assertEquals(HomeEffect.ShowError, awaitItem())
        }
    }
}
