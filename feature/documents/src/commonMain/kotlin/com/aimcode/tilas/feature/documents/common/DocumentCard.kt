package com.aimcode.tilas.feature.documents.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aimcode.tilas.core.designsystem.component.FolderPill
import com.aimcode.tilas.core.designsystem.component.PageThumbnail
import com.aimcode.tilas.core.designsystem.component.ThumbnailShape
import com.aimcode.tilas.core.designsystem.component.TilasCard
import com.aimcode.tilas.core.designsystem.component.TilasIconButton
import com.aimcode.tilas.core.designsystem.icon.TilasIcons
import com.aimcode.tilas.core.designsystem.theme.TilasTheme
import com.aimcode.tilas.core.designsystem.theme.scaledMaxLines
import com.aimcode.tilas.core.i18n.Res
import com.aimcode.tilas.core.i18n.home_doc_meta
import com.aimcode.tilas.core.i18n.home_document_options
import com.aimcode.tilas.core.i18n.home_page_count
import com.aimcode.tilas.core.i18n.shortDate
import com.aimcode.tilas.core.model.Document
import com.aimcode.tilas.core.model.DocumentType
import com.aimcode.tilas.core.model.Folder
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Kartu dokumen Beranda (mockup "1. Beranda"): thumbnail halaman 1 + badge jumlah halaman,
 * judul satu baris, meta "3 halaman · 26 Nov 2026", pill folder, tombol opsi.
 */
@Composable
internal fun DocumentCard(
    document: Document,
    folder: Folder?,
    onClick: () -> Unit,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCard = document.type == DocumentType.CARD
    TilasCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            PageThumbnail(
                imagePath = document.coverThumbPath,
                // Thumbnail ditulis ulang di path yang sama setiap kali halaman diedit.
                cacheKey = document.updatedAt,
                contentDescription = null,
                shape = if (isCard) ThumbnailShape.CARD else ThumbnailShape.DOCUMENT,
                pageCount = document.pageCount.takeIf { it > 0 },
                modifier = Modifier.width(if (isCard) 76.dp else 56.dp).padding(end = 6.dp, bottom = 6.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TilasTheme.tokens.ink,
                    maxLines = scaledMaxLines(),
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        Res.string.home_doc_meta,
                        pluralStringResource(Res.plurals.home_page_count, document.pageCount, document.pageCount),
                        shortDate(document.updatedAt),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
                if (folder != null) {
                    FolderPill(folder.name, folder.color, Modifier.padding(top = 3.dp))
                }
            }
            TilasIconButton(
                icon = TilasIcons.More,
                contentDescription = stringResource(Res.string.home_document_options, document.title),
                onClick = onOptions,
            )
        }
    }
}
