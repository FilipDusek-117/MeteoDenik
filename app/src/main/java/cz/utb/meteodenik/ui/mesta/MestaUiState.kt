package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.model.Mesto

// The whole list screen at one moment. Immutable: a change always produces a new instance.
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val jeDuplikat: Boolean = false
)
