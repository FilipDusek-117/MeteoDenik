package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam

data class MestoSPocasim(
    val mesto: Mesto,
    val pocasi: MeteoZaznam? = null   // null = no data for this city yet
)

// The whole list screen at one moment. Immutable: a change always produces a new instance.
data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val vybraneMestoId: Int? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null   // a reason, not a text: texts live in strings.xml
)
