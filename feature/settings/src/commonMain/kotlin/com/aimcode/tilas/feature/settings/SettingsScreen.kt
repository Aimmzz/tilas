package com.aimcode.tilas.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.HandNote
import com.aimcode.tilas.core.designsystem.component.SectionLabel
import com.aimcode.tilas.core.designsystem.component.TilasCard
import com.aimcode.tilas.core.designsystem.component.TilasDialog
import com.aimcode.tilas.core.designsystem.component.TilasRadioRow
import com.aimcode.tilas.core.designsystem.component.TilasRowDivider
import com.aimcode.tilas.core.designsystem.component.TilasSegmented
import com.aimcode.tilas.core.designsystem.component.TilasSwitchRow
import com.aimcode.tilas.core.designsystem.component.TilasValueRow
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.common_close
import com.aimcode.tilas.core.i18n.common_cancel
import com.aimcode.tilas.core.i18n.labelRes
import com.aimcode.tilas.core.i18n.language_name_english
import com.aimcode.tilas.core.i18n.language_name_indonesian
import com.aimcode.tilas.core.i18n.nameRes
import com.aimcode.tilas.core.i18n.quality_medium_recommended
import com.aimcode.tilas.core.i18n.settings_default_paper
import com.aimcode.tilas.core.i18n.settings_default_quality
import com.aimcode.tilas.core.i18n.settings_dynamic_color
import com.aimcode.tilas.core.i18n.settings_dynamic_color_off
import com.aimcode.tilas.core.i18n.settings_dynamic_color_on
import com.aimcode.tilas.core.i18n.settings_filename
import com.aimcode.tilas.core.i18n.settings_filename_example
import com.aimcode.tilas.core.i18n.settings_language_current
import com.aimcode.tilas.core.i18n.settings_language_english_sub
import com.aimcode.tilas.core.i18n.settings_language_indonesian_sub
import com.aimcode.tilas.core.i18n.settings_language_system
import com.aimcode.tilas.core.i18n.settings_licenses
import com.aimcode.tilas.core.i18n.settings_licenses_fonts
import com.aimcode.tilas.core.i18n.settings_section_about
import com.aimcode.tilas.core.i18n.settings_section_documents
import com.aimcode.tilas.core.i18n.settings_section_language
import com.aimcode.tilas.core.i18n.settings_section_theme
import com.aimcode.tilas.core.i18n.settings_tagline
import com.aimcode.tilas.core.i18n.settings_theme_dark
import com.aimcode.tilas.core.i18n.settings_theme_light
import com.aimcode.tilas.core.i18n.settings_theme_system
import com.aimcode.tilas.core.i18n.settings_title
import com.aimcode.tilas.core.i18n.settings_version
import com.aimcode.tilas.core.model.AppLanguage
import com.aimcode.tilas.core.model.PaperSize
import com.aimcode.tilas.core.model.Quality
import com.aimcode.tilas.core.model.ThemeMode
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val ThemeOptions = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    dynamicColorAvailable: Boolean,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    loadLicenseText: suspend () -> String = { "" },
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(start = 16.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(Res.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TilasTheme.tokens.ink,
        )
        ThemeCard(state, onAction, dynamicColorAvailable)
        LanguageCard(state, onAction)
        DocumentsCard(state, onAction)
        AboutCard(state, onAction)
        HandNote(
            text = stringResource(Res.string.settings_tagline),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        )
    }

    when (state.dialog) {
        SettingsDialog.PAPER -> ChoiceDialog(
            title = stringResource(Res.string.settings_default_paper),
            options = PaperSize.entries,
            selected = state.defaultPaper,
            label = { it.labelRes },
            onSelect = { onAction(SettingsAction.SelectPaper(it)) },
            onDismiss = { onAction(SettingsAction.DismissDialog) },
        )
        SettingsDialog.QUALITY -> ChoiceDialog(
            title = stringResource(Res.string.settings_default_quality),
            options = Quality.entries,
            selected = state.defaultQuality,
            label = { if (it == Quality.MEDIUM) Res.string.quality_medium_recommended else it.labelRes },
            onSelect = { onAction(SettingsAction.SelectQuality(it)) },
            onDismiss = { onAction(SettingsAction.DismissDialog) },
        )
        SettingsDialog.LICENSES -> LicensesDialog(
            loadText = loadLicenseText,
            onDismiss = { onAction(SettingsAction.DismissDialog) },
        )
        null -> Unit
    }
}

@Composable
private fun ThemeCard(state: SettingsUiState, onAction: (SettingsAction) -> Unit, dynamicColorAvailable: Boolean) {
    TilasCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        SectionLabel(stringResource(Res.string.settings_section_theme))
        TilasSegmented(
            options = listOf(
                stringResource(Res.string.settings_theme_system),
                stringResource(Res.string.settings_theme_light),
                stringResource(Res.string.settings_theme_dark),
            ),
            selectedIndex = ThemeOptions.indexOf(state.themeMode),
            onSelect = { onAction(SettingsAction.SelectTheme(ThemeOptions[it])) },
            modifier = Modifier.padding(top = 10.dp),
        )
        if (dynamicColorAvailable) {
            TilasSwitchRow(
                label = stringResource(Res.string.settings_dynamic_color),
                supportingText = stringResource(
                    if (state.dynamicColor) Res.string.settings_dynamic_color_on else Res.string.settings_dynamic_color_off,
                ),
                checked = state.dynamicColor,
                onCheckedChange = { onAction(SettingsAction.SetDynamicColor(it)) },
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun LanguageCard(state: SettingsUiState, onAction: (SettingsAction) -> Unit) {
    val systemName = state.systemLanguage.nameRes?.let { stringResource(it) }.orEmpty()
    TilasCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
        SectionLabel(stringResource(Res.string.settings_section_language), Modifier.padding(top = 6.dp, bottom = 2.dp))
        TilasRadioRow(
            label = stringResource(Res.string.settings_language_system),
            supportingText = stringResource(Res.string.settings_language_current, systemName),
            selected = state.language == AppLanguage.SYSTEM,
            onClick = { onAction(SettingsAction.SelectLanguage(AppLanguage.SYSTEM)) },
        )
        TilasRowDivider()
        TilasRadioRow(
            label = stringResource(Res.string.language_name_indonesian),
            supportingText = stringResource(Res.string.settings_language_indonesian_sub),
            selected = state.language == AppLanguage.INDONESIAN,
            onClick = { onAction(SettingsAction.SelectLanguage(AppLanguage.INDONESIAN)) },
        )
        TilasRowDivider()
        TilasRadioRow(
            label = stringResource(Res.string.language_name_english),
            supportingText = stringResource(Res.string.settings_language_english_sub),
            selected = state.language == AppLanguage.ENGLISH,
            onClick = { onAction(SettingsAction.SelectLanguage(AppLanguage.ENGLISH)) },
        )
    }
}

@Composable
private fun DocumentsCard(state: SettingsUiState, onAction: (SettingsAction) -> Unit) {
    TilasCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
        SectionLabel(stringResource(Res.string.settings_section_documents), Modifier.padding(top = 6.dp, bottom = 2.dp))
        TilasValueRow(
            label = stringResource(Res.string.settings_default_paper),
            value = stringResource(state.defaultPaper.labelRes),
            onClick = { onAction(SettingsAction.ShowDialog(SettingsDialog.PAPER)) },
        )
        TilasRowDivider()
        TilasValueRow(
            label = stringResource(Res.string.settings_default_quality),
            value = stringResource(state.defaultQuality.labelRes),
            onClick = { onAction(SettingsAction.ShowDialog(SettingsDialog.QUALITY)) },
        )
        TilasRowDivider()
        // Hanya info: format nama file otomatis (FileNameFormatter, M2).
        TilasValueRow(
            label = stringResource(Res.string.settings_filename),
            value = stringResource(Res.string.settings_filename_example),
        )
    }
}

@Composable
private fun AboutCard(state: SettingsUiState, onAction: (SettingsAction) -> Unit) {
    TilasCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
        SectionLabel(stringResource(Res.string.settings_section_about), Modifier.padding(top = 6.dp, bottom = 2.dp))
        TilasValueRow(label = stringResource(Res.string.settings_version), value = state.appVersion)
        TilasRowDivider()
        TilasValueRow(
            label = stringResource(Res.string.settings_licenses),
            value = "",
            onClick = { onAction(SettingsAction.ShowDialog(SettingsDialog.LICENSES)) },
        )
    }
}

@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> StringResource,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    TilasDialog(title = title, onDismissRequest = onDismiss, dismissText = stringResource(Res.string.common_cancel)) {
        options.forEachIndexed { index, option ->
            if (index > 0) TilasRowDivider()
            TilasRadioRow(
                label = stringResource(label(option)),
                selected = option == selected,
                onClick = { onSelect(option) },
            )
        }
    }
}

@Composable
private fun LicensesDialog(loadText: suspend () -> String, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { text = loadText() }
    TilasDialog(
        title = stringResource(Res.string.settings_licenses),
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

private val PreviewState = SettingsUiState(appVersion = "0.1.0", systemLanguage = AppLanguage.INDONESIAN)

@Preview
@Composable
private fun SettingsScreenLightPreview() = TilasPreview(dark = false, padded = false) {
    SettingsScreen(PreviewState, {}, dynamicColorAvailable = true, contentPadding = PaddingValues())
}

@Preview
@Composable
private fun SettingsScreenDarkPreview() = TilasPreview(dark = true, padded = false) {
    SettingsScreen(
        PreviewState.copy(themeMode = ThemeMode.DARK, language = AppLanguage.INDONESIAN),
        {},
        dynamicColorAvailable = true,
        contentPadding = PaddingValues(),
    )
}
