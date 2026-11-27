package com.aimcode.tilas.feature.documents.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.EmptyState
import com.aimcode.tilas.core.designsystem.component.TilasFab
import com.aimcode.tilas.core.designsystem.component.HighlightText
import com.aimcode.tilas.core.designsystem.component.SectionLabel
import com.aimcode.tilas.core.designsystem.component.TilasActionRow
import com.aimcode.tilas.core.designsystem.component.TilasBottomSheet
import com.aimcode.tilas.core.designsystem.component.TilasChip
import com.aimcode.tilas.core.designsystem.component.TilasIconButton
import com.aimcode.tilas.core.designsystem.component.TilasLogo
import com.aimcode.tilas.core.designsystem.component.TilasRadioRow
import com.aimcode.tilas.core.designsystem.component.TilasTextField
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.domain.usecase.folder.FolderNameRules
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_scan
import com.aimcode.tilas.core.i18n.doc_action_delete
import com.aimcode.tilas.core.i18n.doc_action_export
import com.aimcode.tilas.core.i18n.doc_action_move
import com.aimcode.tilas.core.i18n.doc_action_rename
import com.aimcode.tilas.core.i18n.doc_action_share
import com.aimcode.tilas.core.i18n.doc_delete_message
import com.aimcode.tilas.core.i18n.doc_delete_title
import com.aimcode.tilas.core.i18n.doc_move_title
import com.aimcode.tilas.core.i18n.doc_rename_hint
import com.aimcode.tilas.core.i18n.doc_rename_title
import com.aimcode.tilas.core.i18n.folder_add_chip
import com.aimcode.tilas.core.i18n.folder_create
import com.aimcode.tilas.core.i18n.folder_name_hint
import com.aimcode.tilas.core.i18n.folder_new
import com.aimcode.tilas.core.i18n.folder_none
import com.aimcode.tilas.core.i18n.home_doc_count
import com.aimcode.tilas.core.i18n.home_empty_note
import com.aimcode.tilas.core.i18n.home_empty_title
import com.aimcode.tilas.core.i18n.home_filter_all
import com.aimcode.tilas.core.i18n.home_no_results_note
import com.aimcode.tilas.core.i18n.home_no_results_title
import com.aimcode.tilas.core.i18n.home_search_placeholder
import com.aimcode.tilas.core.i18n.home_section_name
import com.aimcode.tilas.core.i18n.home_section_recent
import com.aimcode.tilas.core.i18n.home_sort_date
import com.aimcode.tilas.core.i18n.home_sort_name
import com.aimcode.tilas.core.i18n.home_title
import com.aimcode.tilas.core.i18n.home_title_highlight
import com.aimcode.tilas.core.i18n.nav_settings
import com.aimcode.tilas.core.model.SortOrder
import com.aimcode.tilas.core.common.FileNameFormatter
import com.aimcode.tilas.feature.documents.common.ConfirmDeleteDialog
import com.aimcode.tilas.feature.documents.common.DocumentCard
import com.aimcode.tilas.feature.documents.common.NameDialog
import com.aimcode.tilas.feature.documents.preview.PreviewData
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val KEY_HEADER = "header"
private const val KEY_SEARCH = "search"
private const val KEY_CHIPS = "chips"
private const val KEY_SECTION = "section"
private const val KEY_EMPTY = "empty"
private const val KEY_FAB_SPACE = "fab_space"
private val FAB_SPACE = 88.dp

@Composable
fun HomeScreen(
    state: HomeUiState,
    onAction: (HomeAction) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val foldersById = remember(state.folders) { state.folders.associateBy { it.id } }
    Box(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            item(key = KEY_HEADER) { HomeHeader(state, onAction) }
            item(key = KEY_SEARCH) {
                TilasTextField(
                    value = state.query,
                    onValueChange = { onAction(HomeAction.QueryChange(it)) },
                    placeholder = stringResource(Res.string.home_search_placeholder),
                    leadingIcon = TilasIcons.Search,
                    withShadow = true,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 19.dp, top = 14.dp),
                )
            }
            item(key = KEY_CHIPS) { FolderChips(state, onAction) }
            item(key = KEY_SECTION) { SortHeader(state.sortOrder, onAction) }

            if (!state.isLoading && state.documents.isEmpty()) {
                item(key = KEY_EMPTY) { HomeEmpty(filtering = state.isFiltering, onScan = { onAction(HomeAction.StartScan) }) }
            }
            items(state.documents, key = { it.id }) { document ->
                DocumentCard(
                    document = document,
                    folder = document.folderId?.let(foldersById::get),
                    onClick = { onAction(HomeAction.OpenDocument(document)) },
                    onOptions = { onAction(HomeAction.ShowOptions(document)) },
                    modifier = Modifier.padding(start = 16.dp, end = 20.dp, top = 6.dp, bottom = 6.dp),
                )
            }
            // Ruang supaya kartu terakhir tidak tertutup FAB.
            item(key = KEY_FAB_SPACE) { Spacer(Modifier.height(FAB_SPACE)) }
        }
        if (state.documents.isNotEmpty()) {
            TilasFab(
                text = stringResource(Res.string.common_scan),
                icon = TilasIcons.Scan,
                onClick = { onAction(HomeAction.StartScan) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(contentPadding)
                    .padding(end = 20.dp, bottom = 16.dp),
            )
        }
    }
    HomeOverlays(state, onAction)
}

@Composable
private fun HomeHeader(state: HomeUiState, onAction: (HomeAction) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TilasLogo(Modifier.weight(1f))
            TilasIconButton(
                icon = TilasIcons.Settings,
                contentDescription = stringResource(Res.string.nav_settings),
                onClick = { onAction(HomeAction.OpenSettings) },
            )
        }
        HighlightText(
            text = stringResource(Res.string.home_title),
            highlight = stringResource(Res.string.home_title_highlight),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            text = pluralStringResource(Res.plurals.home_doc_count, state.totalCount, state.totalCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun FolderChips(state: HomeUiState, onAction: (HomeAction) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            TilasChip(
                label = stringResource(Res.string.home_filter_all, state.totalCount),
                selected = state.selectedFolderId == null,
                onClick = { onAction(HomeAction.SelectFolder(null)) },
            )
        }
        items(state.folders, key = { it.id }) { folder ->
            TilasChip(
                label = folder.name,
                selected = state.selectedFolderId == folder.id,
                folderColor = folder.color,
                onClick = {
                    val next = if (state.selectedFolderId == folder.id) null else folder.id
                    onAction(HomeAction.SelectFolder(next))
                },
            )
        }
        item(key = "add") {
            TilasChip(
                label = stringResource(Res.string.folder_add_chip),
                selected = false,
                leadingIcon = TilasIcons.Plus,
                onClick = { onAction(HomeAction.StartCreateFolder) },
            )
        }
    }
}

@Composable
private fun SortHeader(sortOrder: SortOrder, onAction: (HomeAction) -> Unit) {
    val byName = sortOrder == SortOrder.NAME_ASC
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionLabel(
            text = stringResource(if (byName) Res.string.home_section_name else Res.string.home_section_recent),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(if (byName) Res.string.home_sort_name else Res.string.home_sort_date),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button) { onAction(HomeAction.ToggleSort) }
                .padding(horizontal = 8.dp, vertical = 14.dp),
        )
    }
}

@Composable
private fun HomeEmpty(filtering: Boolean, onScan: () -> Unit) {
    if (filtering) {
        EmptyState(
            title = stringResource(Res.string.home_no_results_title),
            note = stringResource(Res.string.home_no_results_note),
        )
    } else {
        EmptyState(
            title = stringResource(Res.string.home_empty_title),
            note = stringResource(Res.string.home_empty_note),
            actionText = stringResource(Res.string.common_scan),
            actionIcon = TilasIcons.Scan,
            onAction = onScan,
        )
    }
}

@Composable
private fun HomeOverlays(state: HomeUiState, onAction: (HomeAction) -> Unit) {
    when (val sheet = state.sheet) {
        is HomeSheet.DocumentOptions -> TilasBottomSheet(
            onDismissRequest = { onAction(HomeAction.DismissSheet) },
            title = sheet.document.title,
        ) {
            TilasActionRow(TilasIcons.Share, stringResource(Res.string.doc_action_share), { onAction(HomeAction.ShareDocument) })
            TilasActionRow(TilasIcons.Download, stringResource(Res.string.doc_action_export), { onAction(HomeAction.ExportDocument) })
            TilasActionRow(TilasIcons.Edit, stringResource(Res.string.doc_action_rename), { onAction(HomeAction.StartRename) })
            TilasActionRow(TilasIcons.FolderMove, stringResource(Res.string.doc_action_move), { onAction(HomeAction.StartMove) })
            TilasActionRow(
                TilasIcons.Trash,
                stringResource(Res.string.doc_action_delete),
                { onAction(HomeAction.StartDelete) },
                destructive = true,
            )
        }
        is HomeSheet.MoveToFolder -> TilasBottomSheet(
            onDismissRequest = { onAction(HomeAction.DismissSheet) },
            title = stringResource(Res.string.doc_move_title),
        ) {
            TilasRadioRow(
                label = stringResource(Res.string.folder_none),
                selected = sheet.document.folderId == null,
                onClick = { onAction(HomeAction.MoveTo(null)) },
            )
            state.folders.forEach { folder ->
                TilasRadioRow(
                    label = folder.name,
                    selected = sheet.document.folderId == folder.id,
                    onClick = { onAction(HomeAction.MoveTo(folder.id)) },
                )
            }
        }
        null -> Unit
    }

    when (val dialog = state.dialog) {
        is HomeDialog.Rename -> NameDialog(
            title = stringResource(Res.string.doc_rename_title),
            value = dialog.title,
            placeholder = stringResource(Res.string.doc_rename_hint),
            onValueChange = { onAction(HomeAction.RenameTextChange(it)) },
            confirmEnabled = FileNameFormatter.sanitize(dialog.title).isNotEmpty(),
            onConfirm = { onAction(HomeAction.ConfirmDialog) },
            onDismiss = { onAction(HomeAction.DismissDialog) },
            maxLength = FileNameFormatter.MAX_LENGTH,
        )
        is HomeDialog.ConfirmDelete -> ConfirmDeleteDialog(
            title = stringResource(Res.string.doc_delete_title),
            message = stringResource(Res.string.doc_delete_message, dialog.document.title),
            onConfirm = { onAction(HomeAction.ConfirmDialog) },
            onDismiss = { onAction(HomeAction.DismissDialog) },
        )
        is HomeDialog.CreateFolder -> NameDialog(
            title = stringResource(Res.string.folder_new),
            value = dialog.name,
            placeholder = stringResource(Res.string.folder_name_hint),
            onValueChange = { onAction(HomeAction.FolderNameChange(it)) },
            confirmEnabled = FolderNameRules.normalize(dialog.name) != null,
            onConfirm = { onAction(HomeAction.ConfirmDialog) },
            onDismiss = { onAction(HomeAction.DismissDialog) },
            confirmText = stringResource(Res.string.folder_create),
            maxLength = FolderNameRules.MAX_LENGTH,
            color = dialog.color,
            onColorChange = { onAction(HomeAction.FolderColorChange(it)) },
        )
        null -> Unit
    }
}

@Preview
@Composable
private fun HomeLightPreview() = TilasPreview(dark = false, padded = false) {
    HomeScreen(PreviewData.homeState, onAction = {}, contentPadding = PaddingValues())
}

@Preview
@Composable
private fun HomeDarkPreview() = TilasPreview(dark = true, padded = false) {
    HomeScreen(PreviewData.homeState, onAction = {}, contentPadding = PaddingValues())
}

@Preview
@Composable
private fun HomeEmptyLightPreview() = TilasPreview(dark = false, padded = false) {
    HomeScreen(HomeUiState(isLoading = false), onAction = {}, contentPadding = PaddingValues())
}

@Preview
@Composable
private fun HomeEmptyDarkPreview() = TilasPreview(dark = true, padded = false) {
    HomeScreen(HomeUiState(isLoading = false), onAction = {}, contentPadding = PaddingValues())
}
