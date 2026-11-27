package com.aimcode.tilas.feature.documents.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.FolderColorPicker
import com.aimcode.tilas.core.designsystem.component.SectionLabel
import com.aimcode.tilas.core.designsystem.component.TilasDialog
import com.aimcode.tilas.core.designsystem.component.TilasTextField
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_cancel
import com.aimcode.tilas.core.i18n.common_delete
import com.aimcode.tilas.core.i18n.common_save
import com.aimcode.tilas.core.i18n.folder_color
import com.aimcode.tilas.core.model.FolderColor
import org.jetbrains.compose.resources.stringResource

/** Dialog satu kolom teks (ganti nama dokumen/folder, buat folder). [color] non-null menampilkan pemilih warna. */
@Composable
internal fun NameDialog(
    title: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    confirmEnabled: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = stringResource(Res.string.common_save),
    maxLength: Int = Int.MAX_VALUE,
    color: FolderColor? = null,
    onColorChange: (FolderColor) -> Unit = {},
) {
    val focus = remember { FocusRequester() }
    TilasDialog(
        title = title,
        onDismissRequest = onDismiss,
        dismissText = stringResource(Res.string.common_cancel),
        confirmText = confirmText,
        onConfirm = onConfirm,
        confirmEnabled = confirmEnabled,
    ) {
        TilasTextField(
            value = value,
            onValueChange = { onValueChange(it.take(maxLength)) },
            placeholder = placeholder,
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (confirmEnabled) onConfirm() }),
        )
        if (color != null) {
            Column(modifier = Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel(stringResource(Res.string.folder_color))
                FolderColorPicker(selected = color, onSelect = onColorChange)
            }
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}

@Composable
internal fun ColorDialog(
    title: String,
    color: FolderColor,
    onColorChange: (FolderColor) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    TilasDialog(
        title = title,
        onDismissRequest = onDismiss,
        dismissText = stringResource(Res.string.common_cancel),
        confirmText = stringResource(Res.string.common_save),
        onConfirm = onConfirm,
    ) {
        FolderColorPicker(selected = color, onSelect = onColorChange)
    }
}

@Composable
internal fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    TilasDialog(
        title = title,
        onDismissRequest = onDismiss,
        dismissText = stringResource(Res.string.common_cancel),
        confirmText = stringResource(Res.string.common_delete),
        onConfirm = onConfirm,
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
