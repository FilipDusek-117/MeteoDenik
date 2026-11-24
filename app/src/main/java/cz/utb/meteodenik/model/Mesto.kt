package cz.utb.meteodenik.model

// Since lesson 11 the temperature is not part of the city: it comes from the network as MeteoZaznam.
data class Mesto(
    val id: Int,
    val nazev: String,
    val sirka: Double,   // latitude — the API cannot be asked without coordinates
    val delka: Double    // longitude
)
