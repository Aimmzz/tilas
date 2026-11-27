package com.aimcode.tilas.feature.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

@Composable
internal actual fun rememberStoragePermissionLauncher(onResult: (granted: Boolean) -> Unit): () -> Unit {
    val callback by rememberUpdatedState(onResult)
    return remember { { callback(true) } }
}
