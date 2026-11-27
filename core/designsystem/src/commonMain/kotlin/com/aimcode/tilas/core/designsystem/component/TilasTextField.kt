package com.aimcode.tilas.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.modifier.hardShadow
import com.aimcode.tilas.core.designsystem.preview.TilasPreview
import com.aimcode.tilas.core.designsystem.theme.TilasShapeTokens
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.home_search_placeholder
import com.aimcode.tilas.core.i18n.settings_filename_example
import org.jetbrains.compose.resources.stringResource

/**
 * Field teks Tilas: tinggi ≥ 50 dp, latar kartu, garis 2 dp, radius 14.
 * [withShadow] = bayangan 3 dp (field cari); form biasa tanpa bayangan.
 */
@Composable
public fun TilasTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    withShadow: Boolean = false,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val tokens = TilasTheme.tokens
    val shape = TilasShapeTokens.Field
    val textStyle = MaterialTheme.typography.bodyLarge.copy(color = tokens.ink)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = singleLine,
        textStyle = textStyle,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier
            .then(if (withShadow) Modifier.hardShadow(shape, tokens.hardShadow, tokens.shadowOffsetSmall) else Modifier)
            .heightIn(min = 50.dp)
            .background(tokens.cardSurface, shape)
            .border(tokens.borderThin, tokens.outlineStrong, shape),
        decorationBox = { inner ->
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, style = textStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    inner()
                }
            }
        },
    )
}

@Preview
@Composable
private fun TilasTextFieldLightPreview() = TilasPreview(dark = false) { TextFieldSample() }

@Preview
@Composable
private fun TilasTextFieldDarkPreview() = TilasPreview(dark = true) { TextFieldSample() }

@Composable
private fun TextFieldSample() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TilasTextField(
            value = "",
            onValueChange = {},
            placeholder = stringResource(Res.string.home_search_placeholder),
            leadingIcon = TilasIcons.Search,
            withShadow = true,
            modifier = Modifier.fillMaxWidth(),
        )
        TilasTextField(
            value = stringResource(Res.string.settings_filename_example),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
