package com.aimcode.tilas.core.storage

import com.aimcode.tilas.core.storage.export.ExportGateway
import com.aimcode.tilas.core.storage.export.SaveCollection
import okio.Path

/** Stub sampai fase iOS (UIActivityViewController, Files app). */
internal class IosExportGateway : ExportGateway {
    override fun needsWritePermission(): Boolean = false

    override fun save(files: List<Path>, mimeType: String, collection: SaveCollection): List<String> = unsupported()

    override fun share(files: List<Path>, mimeType: String): Unit = unsupported()

    override fun open(uri: String, mimeType: String): Boolean = false

    private fun unsupported(): Nothing = throw UnsupportedOperationException("Export is not implemented on iOS yet")
}
