package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.scaledMaxLines
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.home_empty_note
import com.aimcode.tilas.core.i18n.settings_tagline
import org.jetbrains.compose.resources.stringResource

private const val TILT_DEGREES = -3f

/** Catatan tulisan tangan (Caveat, warna `primary`, maks 1 baris; 2 kalau huruf diperbesar). Pakai seperlunya (DESIGN §1). */
@Composable
public fun HandNote(
    text: String,
    modifier: Modifier = Modifier,
    tilted: Boolean = false,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        style = TilasTheme.extraTypography.handNote,
        color = MaterialTheme.colorScheme.primary,
        maxLines = scaledMaxLines(),
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        modifier = if (tilted) modifier.rotate(TILT_DEGREES) else modifier,
    )
}

@Preview
@Composable
private fun HandNoteLightPreview() = TilasPreview(dark = false) { HandNoteSample() }

@Preview
@Composable
private fun HandNoteDarkPreview() = TilasPreview(dark = true) { HandNoteSample() }

@Composable
private fun HandNoteSample() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HandNote(stringResource(Res.string.settings_tagline))
        HandNote(stringResource(Res.string.home_empty_note), tilted = true)
    }
}
