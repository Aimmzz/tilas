package com.aimcode.tilas.feature.documents.folders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.EmptyState
import com.aimcode.tilas.core.designsystem.component.FolderSwatch
import com.aimcode.tilas.core.designsystem.component.TilasActionRow
import com.aimcode.tilas.core.designsystem.component.TilasBottomSheet
import com.aimcode.tilas.core.designsystem.component.TilasCard
import com.aimcode.tilas.core.designsystem.component.TilasCompactButton
import com.aimcode.tilas.core.designsystem.component.TilasIconButton
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.scaledMaxLines
import com.aimcode.tilas.core.domain.usecase.folder.FolderNameRules
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.folder_action_color
import com.aimcode.tilas.core.i18n.folder_action_delete
import com.aimcode.tilas.core.i18n.folder_action_rename
import com.aimcode.tilas.core.i18n.folder_color_title
import com.aimcode.tilas.core.i18n.folder_create
import com.aimcode.tilas.core.i18n.folder_delete_message
import com.aimcode.tilas.core.i18n.folder_delete_title
import com.aimcode.tilas.core.i18n.folder_name_hint
import com.aimcode.tilas.core.i18n.folder_new
import com.aimcode.tilas.core.i18n.folder_options
import com.aimcode.tilas.core.i18n.folder_rename_title
import com.aimcode.tilas.core.i18n.folders_doc_count
import com.aimcode.tilas.core.i18n.folders_empty_note
import com.aimcode.tilas.core.i18n.folders_empty_title
import com.aimcode.tilas.core.i18n.folders_title
import com.aimcode.tilas.core.model.Folder
import com.aimcode.tilas.feature.documents.common.ColorDialog
import com.aimcode.tilas.feature.documents.common.ConfirmDeleteDialog
import com.aimcode.tilas.feature.documents.common.NameDialog
import com.aimcode.tilas.feature.documents.preview.PreviewData
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FoldersScreen(
    state: FoldersUiState,
    onAction: (FoldersAction) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 20.dp, top = 18.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.folders_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TilasTheme.tokens.ink,
                    modifier = Modifier.weight(1f),
                )
                TilasCompactButton(
                    text = stringResource(Res.string.folder_new),
                    icon = TilasIcons.Plus,
                    onClick = { onAction(FoldersAction.StartCreate) },
                )
            }
        }
        if (!state.isLoading && state.folders.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = stringResource(Res.string.folders_empty_title),
                    note = stringResource(Res.string.folders_empty_note),
                    actionText = stringResource(Res.string.folder_new),
                    actionIcon = TilasIcons.Plus,
                    onAction = { onAction(FoldersAction.StartCreate) },
                )
            }
        }
        items(state.folders, key = { it.id }) { folder ->
            FolderCard(
                folder = folder,
                onClick = { onAction(FoldersAction.OpenFolder(folder)) },
                onOptions = { onAction(FoldersAction.ShowOptions(folder)) },
                modifier = Modifier.padding(start = 16.dp, end = 20.dp, top = 6.dp, bottom = 6.dp),
            )
        }
    }
    FoldersOverlays(state, onAction)
}

@Composable
private fun FolderCard(folder: Folder, onClick: () -> Unit, onOptions: () -> Unit, modifier: Modifier = Modifier) {
    TilasCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            FolderSwatch(folder.color)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TilasTheme.tokens.ink,
                    maxLines = scaledMaxLines(),
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = pluralStringResource(Res.plurals.folders_doc_count, folder.documentCount, folder.documentCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TilasIconButton(
                icon = TilasIcons.More,
                contentDescription = stringResource(Res.string.folder_options, folder.name),
                onClick = onOptions,
            )
        }
    }
}

@Composable
private fun FoldersOverlays(state: FoldersUiState, onAction: (FoldersAction) -> Unit) {
    state.optionsFor?.let { folder ->
        TilasBottomSheet(onDismissRequest = { onAction(FoldersAction.DismissOptions) }, title = folder.name) {
            TilasActionRow(TilasIcons.Edit, stringResource(Res.string.folder_action_rename), { onAction(FoldersAction.StartRename) })
            TilasActionRow(TilasIcons.Palette, stringResource(Res.string.folder_action_color), { onAction(FoldersAction.StartChangeColor) })
            TilasActionRow(
                TilasIcons.Trash,
                stringResource(Res.string.folder_action_delete),
                { onAction(FoldersAction.StartDelete) },
                destructive = true,
            )
        }
    }

    val confirm = { onAction(FoldersAction.ConfirmDialog) }
    val dismiss = { onAction(FoldersAction.DismissDialog) }
    when (val dialog = state.dialog) {
        is FoldersDialog.Create -> NameDialog(
            title = stringResource(Res.string.folder_new),
            value = dialog.name,
            placeholder = stringResource(Res.string.folder_name_hint),
            onValueChange = { onAction(FoldersAction.NameChange(it)) },
            confirmEnabled = FolderNameRules.normalize(dialog.name) != null,
            onConfirm = confirm,
            onDismiss = dismiss,
            confirmText = stringResource(Res.string.folder_create),
            maxLength = FolderNameRules.MAX_LENGTH,
            color = dialog.color,
            onColorChange = { onAction(FoldersAction.ColorChange(it)) },
        )
        is FoldersDialog.Rename -> NameDialog(
            title = stringResource(Res.string.folder_rename_title),
            value = dialog.name,
            placeholder = stringResource(Res.string.folder_name_hint),
            onValueChange = { onAction(FoldersAction.NameChange(it)) },
            confirmEnabled = FolderNameRules.normalize(dialog.name) != null,
            onConfirm = confirm,
            onDismiss = dismiss,
            maxLength = FolderNameRules.MAX_LENGTH,
        )
        is FoldersDialog.ChangeColor -> ColorDialog(
            title = stringResource(Res.string.folder_color_title),
            color = dialog.color,
            onColorChange = { onAction(FoldersAction.ColorChange(it)) },
            onConfirm = confirm,
            onDismiss = dismiss,
        )
        is FoldersDialog.ConfirmDelete -> ConfirmDeleteDialog(
            title = stringResource(Res.string.folder_delete_title),
            message = stringResource(Res.string.folder_delete_message, dialog.folder.name),
            onConfirm = confirm,
            onDismiss = dismiss,
        )
        null -> Unit
    }
}

@Preview
@Composable
private fun FoldersLightPreview() = TilasPreview(dark = false, padded = false) {
    FoldersScreen(PreviewData.foldersState, onAction = {}, contentPadding = PaddingValues())
}

@Preview
@Composable
private fun FoldersDarkPreview() = TilasPreview(dark = true, padded = false) {
    FoldersScreen(PreviewData.foldersState, onAction = {}, contentPadding = PaddingValues())
}

@Preview
@Composable
private fun FoldersEmptyLightPreview() = TilasPreview(dark = false, padded = false) {
    FoldersScreen(FoldersUiState(isLoading = false), onAction = {}, contentPadding = PaddingValues())
}

@Preview
@Composable
private fun FoldersEmptyDarkPreview() = TilasPreview(dark = true, padded = false) {
    FoldersScreen(FoldersUiState(isLoading = false), onAction = {}, contentPadding = PaddingValues())
}
