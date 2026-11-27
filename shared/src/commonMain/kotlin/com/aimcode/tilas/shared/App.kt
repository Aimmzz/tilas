package com.aimcode.tilas.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.app_name
import org.jetbrains.compose.resources.stringResource

/**
 * Root composable Tilas. Dipanggil dari `MainActivity` (Android) dan `MainViewController` (iOS).
 * M0: hanya placeholder. Tema, NavHost, dan bottom bar datang di M1.
 */
@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
        }
    }
}
