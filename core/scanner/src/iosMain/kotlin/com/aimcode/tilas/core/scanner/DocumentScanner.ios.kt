package com.aimcode.tilas.core.scanner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.aimcode.tilas.core.common.AppError

// Stub sampai fase iOS (VisionKit `VNDocumentCameraViewController` dan PHPicker).

@Composable
public actual fun rememberDocumentScanner(onResult: (ScanResult) -> Unit): DocumentScannerLauncher {
    val callback by rememberUpdatedState(onResult)
    return remember { DocumentScannerLauncher { callback(ScanResult.Failed(AppError.ScannerUnavailable)) } }
}

@Composable
public actual fun rememberImagePicker(onResult: (List<String>) -> Unit): ImagePickerLauncher {
    val callback by rememberUpdatedState(onResult)
    return remember { ImagePickerLauncher { callback(emptyList()) } }
}
