package com.aimcode.tilas.core.scanner

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.aimcode.tilas.core.common.AppError
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult

@Composable
public actual fun rememberDocumentScanner(onResult: (ScanResult) -> Unit): DocumentScannerLauncher {
    val activity = LocalActivity.current
    val callback by rememberUpdatedState(onResult)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        callback(
            if (result.resultCode == Activity.RESULT_OK) {
                val pages = GmsDocumentScanningResult.fromActivityResultIntent(result.data)?.pages.orEmpty()
                if (pages.isEmpty()) ScanResult.Cancelled else ScanResult.Success(pages.map { ScannedPage(it.imageUri.toString()) })
            } else {
                ScanResult.Cancelled
            },
        )
    }
    return remember(activity, launcher) {
        DocumentScannerLauncher { config ->
            if (activity == null) {
                callback(ScanResult.Failed(AppError.ScannerUnavailable))
                return@DocumentScannerLauncher
            }
            // Gagal membuka scanner (Play services tidak ada, perangkat tidak didukung, modul belum terpasang, RAM kurang).
            val started = runCatching {
                GmsDocumentScanning.getClient(config.toOptions())
                    .getStartScanIntent(activity)
                    .addOnSuccessListener { sender -> launcher.launch(IntentSenderRequest.Builder(sender).build()) }
                    .addOnFailureListener { callback(ScanResult.Failed(AppError.ScannerUnavailable)) }
            }
            if (started.isFailure) callback(ScanResult.Failed(AppError.ScannerUnavailable))
        }
    }
}

private fun ScanConfig.toOptions(): GmsDocumentScannerOptions =
    GmsDocumentScannerOptions.Builder()
        .setGalleryImportAllowed(allowGalleryImport)
        .apply { if (pageLimit > 0) setPageLimit(pageLimit) }
        .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
        // Mode BASE: filter dibuat sendiri di editor Tilas, jadi tidak ada dua UI filter.
        .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_BASE)
        .build()

@Composable
public actual fun rememberImagePicker(onResult: (List<String>) -> Unit): ImagePickerLauncher {
    val callback by rememberUpdatedState(onResult)
    val single = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        callback(listOfNotNull(uri?.toString()))
    }
    // PickMultipleVisualMedia butuh maxItems >= 2 dan ditetapkan saat launcher dibuat.
    val multiple = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MAX_PICK)) { uris ->
        callback(uris.map { it.toString() })
    }
    return remember(single, multiple) {
        ImagePickerLauncher { maxItems ->
            val request = PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly)
                .apply { if (maxItems > 1) setMaxItems(maxItems.coerceAtMost(MAX_PICK)) }
                .build()
            if (maxItems <= 1) single.launch(request) else multiple.launch(request)
        }
    }
}

private const val MAX_PICK = 50
