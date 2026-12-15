package cz.utb.meteodenik.ui.mesta

// Separate from MestaUiState: the history has nothing in common with Room, DataStore or the refresh.
data class HistorieUiState(
    val nacitaSe: Boolean = false,
    val hodnoty: List<Double> = emptyList(),   // °C, one value per day
    val chyba: String? = null
)
