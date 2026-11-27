package com.aimcode.tilas.feature.settings.licenses

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.SectionLabel
import com.aimcode.tilas.core.designsystem.component.TilasCard
import com.aimcode.tilas.core.designsystem.component.TilasDialog
import com.aimcode.tilas.core.designsystem.component.TilasIconButton
import com.aimcode.tilas.core.designsystem.component.TilasRowDivider
import com.aimcode.tilas.core.designsystem.component.TilasTextRow
import com.aimcode.tilas.core.designsystem.component.TilasTopBar
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_back
import com.aimcode.tilas.core.i18n.common_close
import com.aimcode.tilas.core.i18n.licenses_empty
import com.aimcode.tilas.core.i18n.licenses_font_license
import com.aimcode.tilas.core.i18n.licenses_font_names
import com.aimcode.tilas.core.i18n.licenses_open_hint
import com.aimcode.tilas.core.i18n.licenses_section_fonts
import com.aimcode.tilas.core.i18n.licenses_section_libraries
import com.aimcode.tilas.core.i18n.settings_licenses
import com.aimcode.tilas.core.i18n.settings_licenses_fonts
import com.aimcode.tilas.core.model.OpenSourceLibrary
import com.aimcode.tilas.core.model.OpenSourceLicense
import org.jetbrains.compose.resources.stringResource

/** Daftar lisensi open source (SPEC §7.7): font OFL di atas, lalu semua library yang dibundel. */
@Composable
fun LicensesScreen(
    state: LicensesUiState,
    onAction: (LicensesAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    loadFontLicense: suspend () -> String = { "" },
) {
    Column(modifier.fillMaxSize()) {
        TilasTopBar(
            title = stringResource(Res.string.settings_licenses),
            showDivider = true,
            navigationIcon = { TilasIconButton(TilasIcons.Back, stringResource(Res.string.common_back), onBack) },
        )
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp + bottom),
        ) {
            item(key = "fonts") {
                TilasCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    SectionLabel(stringResource(Res.string.licenses_section_fonts), Modifier.padding(top = 6.dp, bottom = 2.dp))
                    TilasTextRow(
                        label = stringResource(Res.string.licenses_font_names),
                        supportingText = stringResource(Res.string.licenses_font_license),
                        onClick = { onAction(LicensesAction.ShowFontLicense) },
                    )
                }
            }
            if (!state.isLoading) {
                item(key = "libraries_header") {
                    Column(Modifier.padding(top = 20.dp, bottom = 4.dp, start = 4.dp, end = 4.dp)) {
                        SectionLabel(stringResource(Res.string.licenses_section_libraries, state.libraries.size))
                        Text(
                            text = stringResource(
                                if (state.libraries.isEmpty()) Res.string.licenses_empty else Res.string.licenses_open_hint,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            itemsIndexed(state.libraries, key = { _, library -> library.id }) { index, library ->
                if (index > 0) TilasRowDivider(Modifier.padding(horizontal = 4.dp))
                LibraryRow(library, onClick = { onAction(LicensesAction.OpenLibrary(library)) })
            }
        }
    }

    if (state.showFontLicense) {
        FontLicenseDialog(loadText = loadFontLicense, onDismiss = { onAction(LicensesAction.DismissFontLicense) })
    }
}

@Composable
private fun LibraryRow(library: OpenSourceLibrary, onClick: () -> Unit) {
    val details = listOfNotNull(library.version) + library.licenses.map { it.name }
    TilasTextRow(
        label = library.name,
        supportingText = details.joinToString(" · ").ifEmpty { null },
        onClick = if (library.licenses.any { it.url != null }) onClick else null,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun FontLicenseDialog(loadText: suspend () -> String, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { text = loadText() }
    TilasDialog(
        title = stringResource(Res.string.licenses_section_fonts),
        onDismissRequest = onDismiss,
        dismissText = stringResource(Res.string.common_close),
    ) {
        Text(stringResource(Res.string.settings_licenses_fonts), style = MaterialTheme.typography.titleSmall)
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 8.dp)
                .heightIn(max = 320.dp)
                .verticalScroll(rememberScrollState()),
        )
    }
}

private val Apache = OpenSourceLicense("The Apache License, Version 2.0", "https://www.apache.org/licenses/LICENSE-2.0")

private val PreviewState = LicensesUiState(
    isLoading = false,
    libraries = listOf(
        OpenSourceLibrary("io.coil-kt.coil3:coil", "coil", "3.3.0", listOf(Apache)),
        OpenSourceLibrary("androidx.compose.ui:ui", "Compose UI", "1.9.0", listOf(Apache)),
        OpenSourceLibrary("io.insert-koin:koin-core", "Koin", "4.2.2", listOf(Apache)),
    ),
)

@Preview
@Composable
private fun LicensesScreenLightPreview() = TilasPreview(dark = false, padded = false) {
    LicensesScreen(PreviewState, {}, {})
}

@Preview
@Composable
private fun LicensesScreenDarkPreview() = TilasPreview(dark = true, padded = false) {
    LicensesScreen(PreviewState, {}, {})
}
