package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_cancel
import com.aimcode.tilas.core.i18n.common_ok
import com.aimcode.tilas.core.i18n.settings_licenses
import com.aimcode.tilas.core.i18n.settings_licenses_fonts
import org.jetbrains.compose.resources.stringResource

/**
 * Dialog bergaya kartu Tilas. Tombol konfirmasi saffron, tombol batal sekunder.
 * Kalau [confirmText] null, hanya tombol [dismissText] yang tampil. [confirmEnabled] = false mematikan tombol konfirmasi.
 */
@Composable
public fun TilasDialog(
    title: String,
    onDismissRequest: () -> Unit,
    dismissText: String,
    modifier: Modifier = Modifier,
    confirmText: String? = null,
    onConfirm: () -> Unit = {},
    confirmEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Dialog(onDismissRequest = onDismissRequest) {
        TilasDialogContent(title, onDismissRequest, dismissText, modifier, confirmText, onConfirm, confirmEnabled, content)
    }
}

@Composable
private fun TilasDialogContent(
    title: String,
    onDismissRequest: () -> Unit,
    dismissText: String,
    modifier: Modifier,
    confirmText: String?,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    TilasCard(
        modifier = modifier.fillMaxWidth().padding(end = 4.dp, bottom = 4.dp),
        contentPadding = PaddingValues(18.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Column(
            modifier = Modifier.padding(top = 12.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            TilasSecondaryButton(dismissText, onDismissRequest, Modifier.weight(1f))
            if (confirmText != null) {
                TilasPrimaryButton(confirmText, onConfirm, Modifier.weight(1f), enabled = confirmEnabled)
            }
        }
    }
}

@Preview
@Composable
private fun TilasDialogLightPreview() = TilasPreview(dark = false) { DialogSample() }

@Preview
@Composable
private fun TilasDialogDarkPreview() = TilasPreview(dark = true) { DialogSample() }

@Composable
private fun DialogSample() {
    TilasDialogContent(
        title = stringResource(Res.string.settings_licenses),
        onDismissRequest = {},
        dismissText = stringResource(Res.string.common_cancel),
        modifier = Modifier,
        confirmText = stringResource(Res.string.common_ok),
        onConfirm = {},
        confirmEnabled = true,
    ) {
        Text(stringResource(Res.string.settings_licenses_fonts), style = MaterialTheme.typography.bodyMedium)
    }
}
