package com.aimcode.tilas.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Ikon garis Tilas (DESIGN §5): stroke 2–2,4, ujung bulat, viewport 24.
 * Warna path hanya placeholder; ikon selalu di-tint oleh `Icon(tint = ...)`.
 */
public object TilasIcons {
    public val Document: ImageVector by lazy {
        lineIcon("Document", 2.2f, "M6 3h8l5 5v13H6z", "M14 3v5h5")
    }
    public val Folder: ImageVector by lazy {
        lineIcon("Folder", 2.2f, "M3 6h6l2 2h10v11H3z")
    }
    public val Settings: ImageVector by lazy {
        lineIcon(
            "Settings", 2.2f,
            "M4 7h10M18 7h2M4 17h4M12 17h8",
            circle(16f, 7f, 2.2f),
            circle(10f, 17f, 2.2f),
        )
    }
    public val Scan: ImageVector by lazy {
        lineIcon(
            "Scan", 2.4f,
            "M4 8V5a1 1 0 0 1 1-1h3M16 4h3a1 1 0 0 1 1 1v3M20 16v3a1 1 0 0 1-1 1h-3M8 20H5a1 1 0 0 1-1-1v-3M4 12h16",
        )
    }
    public val Search: ImageVector by lazy {
        lineIcon("Search", 2.2f, circle(11f, 11f, 7f), "M20 20l-3.5-3.5")
    }
    public val Back: ImageVector by lazy {
        lineIcon("Back", 2.2f, "M19 12H5", "M11 6l-6 6 6 6")
    }
    public val Check: ImageVector by lazy {
        lineIcon("Check", 2.4f, "M5 12.5l4.5 4.5L19 7.5")
    }
    public val ChevronRight: ImageVector by lazy {
        lineIcon("ChevronRight", 2.2f, "M9 6l6 6-6 6")
    }
    public val More: ImageVector by lazy {
        lineIcon("More", 3.6f, "M12 5h.01", "M12 12h.01", "M12 19h.01")
    }

    public val Plus: ImageVector by lazy {
        lineIcon("Plus", 2.4f, "M12 5v14M5 12h14")
    }
    public val Edit: ImageVector by lazy {
        lineIcon("Edit", 2.2f, "M4 20h4L19 9l-4-4L4 16z", "M13.5 6.5l4 4")
    }
    public val Trash: ImageVector by lazy {
        lineIcon("Trash", 2.2f, "M4 7h16", "M9 7V4h6v3", "M6 7l1 13h10l1-13", "M10 11v6M14 11v6")
    }
    public val FolderMove: ImageVector by lazy {
        lineIcon("FolderMove", 2.2f, "M3 6h6l2 2h10v11H3z", "M9 13.5h7", "M13 10.5l3 3-3 3")
    }
    public val Palette: ImageVector by lazy {
        lineIcon(
            "Palette", 2.2f,
            "M12 3a9 9 0 1 0 0 18c1.1 0 1.6-.8 1.6-1.6 0-.9-.7-1.4-.7-2.3 0-.9.7-1.6 1.6-1.6H17a4 4 0 0 0 4-4C21 6.6 17 3 12 3z",
            circle(7.5f, 11f, 1.1f),
            circle(10.5f, 7.5f, 1.1f),
            circle(15f, 7.5f, 1.1f),
        )
    }
    public val Sort: ImageVector by lazy {
        lineIcon("Sort", 2.2f, "M7 4v16M3.5 16.5L7 20l3.5-3.5", "M13 6h8M13 11h6M13 16h4")
    }

    public val Crop: ImageVector by lazy {
        lineIcon("Crop", 2.2f, "M6 2v16h16M2 6h16v16")
    }
    public val Rotate: ImageVector by lazy {
        lineIcon("Rotate", 2.2f, "M20 11a8 8 0 1 0-2.3 5.7", "M20 4v7h-7")
    }
    public val Filter: ImageVector by lazy {
        lineIcon("Filter", 2.2f, circle(9f, 9f, 6f), circle(15f, 15f, 6f))
    }
    public val Rescan: ImageVector by lazy {
        lineIcon("Rescan", 2.2f, "M4 8h3l2-3h6l2 3h3v11H4z", circle(12f, 13f, 3.5f))
    }
    public val Share: ImageVector by lazy {
        lineIcon(
            "Share", 2.2f,
            circle(18f, 5f, 2.5f),
            circle(6f, 12f, 2.5f),
            circle(18f, 19f, 2.5f),
            "M8.2 10.8l7.6-4.4M8.2 13.2l7.6 4.4",
        )
    }
    public val Download: ImageVector by lazy {
        lineIcon("Download", 2.4f, "M12 4v11M7 10l5 5 5-5M5 20h14")
    }
    public val Lock: ImageVector by lazy {
        lineIcon("Lock", 2.2f, "M7 11h10a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-6a2 2 0 0 1 2-2z", "M8 11V7a4 4 0 0 1 8 0v4")
    }
    public val Info: ImageVector by lazy {
        lineIcon("Info", 2.2f, circle(12f, 12f, 9f), "M12 11v6M12 7.5v0.5")
    }

    private fun circle(cx: Float, cy: Float, r: Float): String =
        "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0"

    private fun lineIcon(name: String, strokeWidth: Float, vararg paths: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            paths.forEach { data ->
                addPath(
                    pathData = addPathNodes(data),
                    fill = null,
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = strokeWidth,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
