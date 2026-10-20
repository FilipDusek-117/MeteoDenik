package cz.utb.meteodenik.cv04.prehled

import java.util.Locale

data class Mesto(val nazev: String, val teplota: Double)

// Locale.ROOT keeps the decimal point even on a Czech device
fun Double.jakoCelsia(): String = String.format(Locale.ROOT, "%.1f C", this)

fun Mesto.popis(): String = "$nazev: ${teplota.jakoCelsia()}"

sealed interface StavPrehledu {
    data object Nacita : StavPrehledu
    data object Chyba : StavPrehledu
    data object Prazdno : StavPrehledu
    data class Hotovo(val mesta: List<Mesto>) : StavPrehledu
}

fun StavPrehledu.text(): String = when (this) {
    StavPrehledu.Nacita -> "Načítám…"
    StavPrehledu.Chyba -> "Chyba"
    StavPrehledu.Prazdno -> "Nic tu není"
    is StavPrehledu.Hotovo -> "Měst: ${mesta.size}"
}

class Prehled(private val mesta: List<Mesto>) {
    val stav: StavPrehledu
        get() = if (mesta.isEmpty()) StavPrehledu.Prazdno else StavPrehledu.Hotovo(mesta)

    // Returns null for an empty list
    fun nejteplejsi(): Mesto? = mesta.maxByOrNull { it.teplota }

    fun vypis() {
        mesta.forEach { println(it.popis()) }
        println(stav.text())
        nejteplejsi()?.let { println("Nejtepleji: ${it.nazev} (${it.teplota.jakoCelsia()})") }
    }
}

fun main() {
    Prehled(listOf(Mesto("Zlín", 21.4), Mesto("Brno", 23.0), Mesto("Otrokovice", 20.9))).vypis()
}
