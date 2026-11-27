package com.aimcode.tilas.shared.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.aimcode.tilas.core.designsystem.component.TilasBottomBar
import com.aimcode.tilas.core.designsystem.component.TilasBottomBarItem
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.nav_documents
import com.aimcode.tilas.core.i18n.nav_folders
import com.aimcode.tilas.core.i18n.nav_settings
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.feature.documents.folders.FoldersRoute as FoldersRouteScreen
import com.aimcode.tilas.feature.editor.EditorRoute as EditorRouteScreen
import com.aimcode.tilas.feature.export.ExportFlowHost
import com.aimcode.tilas.feature.export.rememberExportFlowState
import com.aimcode.tilas.feature.scan.ScanFlowHost
import com.aimcode.tilas.feature.scan.card.CardResultRoute as CardResultRouteScreen
import com.aimcode.tilas.feature.scan.rememberScanFlowState
import com.aimcode.tilas.feature.documents.home.HomeRoute as HomeRouteScreen
import com.aimcode.tilas.feature.settings.SettingsRoute as SettingsRouteScreen
import org.jetbrains.compose.resources.stringResource
import kotlin.reflect.KClass

private enum class TopLevel(val route: Any, val routeClass: KClass<*>) {
    DOCUMENTS(HomeRoute, HomeRoute::class),
    FOLDERS(FoldersRoute, FoldersRoute::class),
    SETTINGS(SettingsRoute, SettingsRoute::class),
}

/** Shell navigasi: bottom bar Dokumen / Folder / Pengaturan + NavHost. */
@Composable
internal fun TilasNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    // Folder yang dipilih dari tab Folder, diteruskan ke Beranda sebagai filter.
    var folderRequest by rememberSaveable { mutableStateOf<String?>(null) }
    // Alur scan hidup di atas NavHost: sheet tetap ada saat tab berganti, hasilnya membuka Editor atau Hasil kartu.
    val scanFlow = rememberScanFlowState()
    // Alur export juga di atas NavHost: dibuka dari Editor dan menu dokumen Beranda.
    val exportFlow = rememberExportFlowState()
    val topLevel = destination == null || TopLevel.entries.any { destination.isOn(it) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (topLevel) TilasBottomBar(
                items = TopLevel.entries.map { item ->
                    TilasBottomBarItem(
                        label = stringResource(item.label()),
                        icon = item.icon(),
                        selected = destination.isOn(item),
                        onClick = { navController.navigateTopLevel(item) },
                    )
                },
            )
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        NavHost(navController = navController, startDestination = HomeRoute) {
            composable<HomeRoute> {
                HomeRouteScreen(
                    contentPadding = padding.withStatusBar(),
                    onOpenSettings = { navController.navigateTopLevel(TopLevel.SETTINGS) },
                    onScan = scanFlow::open,
                    onOpenDocument = { id, type -> navController.openDocument(id, type) },
                    onShareDocument = exportFlow::share,
                    onExportDocument = exportFlow::open,
                    folderRequest = folderRequest,
                    onFolderRequestHandled = { folderRequest = null },
                )
            }
            composable<FoldersRoute> {
                FoldersRouteScreen(
                    contentPadding = padding.withStatusBar(),
                    onOpenFolder = { folderId ->
                        folderRequest = folderId
                        navController.navigateTopLevel(TopLevel.DOCUMENTS)
                    },
                )
            }
            composable<SettingsRoute> { SettingsRouteScreen(contentPadding = padding.withStatusBar()) }
            composable<EditorRoute> { entry ->
                val route = entry.toRoute<EditorRoute>()
                EditorRouteScreen(
                    documentId = route.documentId,
                    startPage = route.startPage,
                    onBack = { navController.popBackStack() },
                    onAddPages = scanFlow::addPages,
                    onRescanPage = scanFlow::rescanPage,
                    onExport = exportFlow::open,
                )
            }
            composable<CardResultRoute> { entry ->
                CardResultRouteScreen(
                    documentId = entry.toRoute<CardResultRoute>().documentId,
                    onBack = { navController.popBackStack() },
                    onRescanPage = scanFlow::rescanPage,
                    onAddBack = scanFlow::addCardBack,
                    onExport = { id, layout -> exportFlow.open(id, layout) },
                )
            }
        }
    }
    ScanFlowHost(state = scanFlow, onDocumentCreated = { id, type -> navController.openDocument(id, type) })
    ExportFlowHost(state = exportFlow)
}

/** Dokumen & gambar ke Editor, kartu ke Hasil kartu (SPEC §10). */
private fun NavHostController.openDocument(documentId: String, type: DocumentType) {
    val route: Any = if (type == DocumentType.CARD) CardResultRoute(documentId) else EditorRoute(documentId)
    navigate(route) { launchSingleTop = true }
}

private fun NavDestination?.isOn(item: TopLevel): Boolean =
    this?.hierarchy?.any { it.hasRoute(item.routeClass) } == true

private fun NavHostController.navigateTopLevel(item: TopLevel) {
    navigate(item.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun TopLevel.label() = when (this) {
    TopLevel.DOCUMENTS -> Res.string.nav_documents
    TopLevel.FOLDERS -> Res.string.nav_folders
    TopLevel.SETTINGS -> Res.string.nav_settings
}

private fun TopLevel.icon() = when (this) {
    TopLevel.DOCUMENTS -> TilasIcons.Document
    TopLevel.FOLDERS -> TilasIcons.Folder
    TopLevel.SETTINGS -> TilasIcons.Settings
}
