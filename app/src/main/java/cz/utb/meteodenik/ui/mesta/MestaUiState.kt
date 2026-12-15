package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim

// The whole list screen at one moment. Immutable: a change always produces a new instance.
data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),               // from Room
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS,    // from DataStore
    val nacitaSe: Boolean = false,                              // from memory: refresh running?
    val chyba: DuvodSelhani? = null   // a reason, not a text: texts live in strings.xml
)
