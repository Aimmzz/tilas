package com.aimcode.tilas.feature.scan.card

import com.aimcode.tilas.core.model.CardLayout
import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Page

data class CardResultUiState(
    val isLoading: Boolean = true,
    val documentId: String = "",
    val title: String = "",
    val cardType: CardType? = null,
    /** Maksimal 2: depan lalu belakang. */
    val sides: List<Page> = emptyList(),
    val layout: CardLayout = CardLayout.STACKED,
    val sheet: CardResultSheet? = null,
    /** Crop manual sedang dibuka (menggantikan isi layar). */
    val crop: CardCropState? = null,
    /** Sedang memproses crop; input dikunci dan dialog progres tampil. */
    val isBusy: Boolean = false,
) {
    val front: Page? get() = sides.getOrNull(0)
    val back: Page? get() = sides.getOrNull(1)

    /** Semua sisi yang ada sudah dipotong ke ID-1. */
    val allCropped: Boolean get() = sides.isNotEmpty() && sides.all { it.crop != null }
    val canContinue: Boolean get() = !isLoading && !isBusy && sides.isNotEmpty()
    val showCvvTip: Boolean get() = cardType == CardType.DEBIT_CREDIT
}

/** Bingkai crop manual untuk satu sisi. */
data class CardCropState(
    val pageId: String,
    val sideIndex: Int,
    val imagePath: String,
    val imageWidth: Int,
    val imageHeight: Int,
    val frame: CardFrame,
    val vertical: Boolean,
    /** Dibuka otomatis karena scanner tidak menemukan rasio kartu (SPEC §7.6 langkah 2). */
    val required: Boolean,
)

sealed interface CardResultSheet {
    /** Pilih sisi yang mau di-scan ulang (tombol "Ulangi sisi"). */
    data object RedoSide : CardResultSheet

    /** Aksi untuk sisi [index]: atur potongan atau scan ulang. */
    data class SideOptions(val index: Int) : CardResultSheet
}

sealed interface CardResultAction {
    data object Back : CardResultAction
    data class SelectLayout(val layout: CardLayout) : CardResultAction

    /** Ketuk tile sisi: buka opsi sisi, atau scan sisi belakang kalau belum ada. */
    data class TapSide(val index: Int) : CardResultAction
    data object StartRedo : CardResultAction
    data class RescanSide(val index: Int) : CardResultAction
    data class AdjustCrop(val index: Int) : CardResultAction
    data object DismissSheet : CardResultAction

    data class MoveFrame(val dx: Float, val dy: Float) : CardResultAction
    data class ResizeFrame(val corner: Int, val dx: Float, val dy: Float) : CardResultAction
    data object RotateFrame : CardResultAction
    data object ApplyCrop : CardResultAction
    data object CancelCrop : CardResultAction

    /** "Lanjut simpan": buka sheet export dengan tata letak terpilih. */
    data object Continue : CardResultAction
}

sealed interface CardResultEffect {
    data object NavigateBack : CardResultEffect
    data class RequestRescan(val documentId: String, val pageId: String) : CardResultEffect
    data class RequestAddBack(val documentId: String) : CardResultEffect
    data class RequestExport(val documentId: String, val layout: CardLayout) : CardResultEffect
    data object ShowError : CardResultEffect
}
