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
