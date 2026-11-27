package com.aimcode.tilas.feature.scan.card

import com.aimcode.tilas.core.model.CardType
import com.aimcode.tilas.core.model.Page

data class CardResultUiState(
    val isLoading: Boolean = true,
    val title: String = "",
    val cardType: CardType? = null,
    /** Maksimal 2: depan lalu belakang. */
    val sides: List<Page> = emptyList(),
)

sealed interface CardResultAction {
    data object Back : CardResultAction
}

sealed interface CardResultEffect {
    data object NavigateBack : CardResultEffect
}
