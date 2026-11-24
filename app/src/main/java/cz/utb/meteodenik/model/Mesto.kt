package cz.utb.meteodenik.model

data class Mesto(
    val id: Int,
    val nazev: String,
    val teplotaC: Double?   // null = temperature not known yet, the API will fill it in lesson 11
)
