package cz.utb.meteodenik.model

data class Mesto(
    val nazev: String,
    val teplota: Double
)

// City names are data, not UI texts, so they may live in code.
// In lesson 11 they will be replaced by the Open-Meteo API response.
val UKAZKOVA_MESTA = listOf(
    Mesto("Zlín", 21.4),
    Mesto("Brno", 23.1),
    Mesto("Ostrava", 19.8)
)
