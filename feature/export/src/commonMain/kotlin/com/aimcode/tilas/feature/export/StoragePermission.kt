package com.aimcode.tilas.feature.export

import androidx.compose.runtime.Composable

/**
 * Peluncur izin tulis penyimpanan bersama. Hanya Android 8–9 yang benar-benar meminta izin
 * (`WRITE_EXTERNAL_STORAGE`, maxSdk 28); platform lain langsung melapor `true`.
 */
@Composable
internal expect fun rememberStoragePermissionLauncher(onResult: (granted: Boolean) -> Unit): () -> Unit
