package com.aimcode.tilas.core.common.card

import com.aimcode.tilas.core.model.CardLayout

/** Kotak dalam point PDF (1/72 inci), titik asal di kiri atas halaman. */
public data class SheetRect(val left: Float, val top: Float, val width: Float, val height: Float)

/**
 * Lembar cetak kartu (SPEC §7.6): A4 tegak, kartu ukuran asli, rata tengah horizontal, mulai 25 mm dari atas.
 * Atas-bawah berjarak 10 mm, berdampingan berjarak 8 mm. Dipakai export PDF/gambar dan pratinjau di layar hasil.
 */
public object CardSheetLayout {
    public const val PAGE_WIDTH_PT: Float = 595f
    public const val PAGE_HEIGHT_PT: Float = 842f
    public const val TOP_MARGIN_MM: Float = 25f
    public const val STACKED_GAP_MM: Float = 10f
    public const val SIDE_BY_SIDE_GAP_MM: Float = 8f

    private const val PT_PER_MM = 72f / 25.4f

    public fun mmToPt(mm: Float): Float = mm * PT_PER_MM

    /**
     * Posisi tiap sisi kartu di halaman. [vertical] per sisi (kartu tegak memakai ukuran ditukar).
     * Satu sisi saja ditaruh di posisi pertama.
     */
    public fun place(layout: CardLayout, vertical: List<Boolean>): List<SheetRect> {
        val sizes = vertical.map { cardSize(it) }
        val top = mmToPt(TOP_MARGIN_MM)
        return when (layout) {
            CardLayout.STACKED -> {
                val gap = mmToPt(STACKED_GAP_MM)
                var y = top
                sizes.map { (w, h) ->
                    SheetRect((PAGE_WIDTH_PT - w) / 2f, y, w, h).also { y += h + gap }
                }
            }
            CardLayout.SIDE_BY_SIDE -> {
                val gap = mmToPt(SIDE_BY_SIDE_GAP_MM)
                val total = sizes.sumOf { it.first.toDouble() }.toFloat() + gap * (sizes.size - 1).coerceAtLeast(0)
                var x = (PAGE_WIDTH_PT - total) / 2f
                sizes.map { (w, h) ->
                    SheetRect(x, top, w, h).also { x += w + gap }
                }
            }
        }
    }

    /** Ukuran kartu di kertas dalam point: 85,6 × 54 mm ≈ 242,6 × 153,1 pt. */
    public fun cardSize(vertical: Boolean): Pair<Float, Float> {
        val w = mmToPt(IdCard.WIDTH_MM)
        val h = mmToPt(IdCard.HEIGHT_MM)
        return if (vertical) h to w else w to h
    }
}
