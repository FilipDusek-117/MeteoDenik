package cz.utb.meteodenik.model

/** A city with its latest measurement. Lives in model, because the data layer builds it without knowing ui. */
data class MestoSPocasim(
    val mesto: Mesto,
    val pocasi: MeteoZaznam? = null   // null = no measurement for this city yet
)
