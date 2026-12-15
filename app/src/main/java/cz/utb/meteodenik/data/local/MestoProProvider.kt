package cz.utb.meteodenik.data.local

/** NOT an @Entity — a query result for MestaProvider: a city and its latest temperature (null = not measured yet). */
data class MestoProProvider(
    val id: Int,
    val nazev: String,
    val sirka: Double,
    val delka: Double,
    val teplota: Double?
)
