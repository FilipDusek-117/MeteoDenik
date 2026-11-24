package cz.utb.meteodenik.navigace

import kotlinx.serialization.Serializable

@Serializable
data object Seznam

@Serializable
data class Detail(val mestoId: Int)   // only the id travels, the screen loads the city itself

@Serializable
data object Hledani   // city search (bonus 11.3)
