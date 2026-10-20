package cz.utb.meteodenik.cv04.model

import java.time.LocalDateTime
import java.util.Locale

data class Souradnice(val sirka: Double, val delka: Double)

data class Mesto(
    val id: Long,
    val nazev: String,
    val souradnice: Souradnice,
    val pripnute: Boolean = false,
)

data class Mereni(
    val mestoId: Long,
    val teplota: Double,
    val cas: LocalDateTime,
    val poznamka: String? = null,
)

sealed interface StavObrazovky {
    data object Nacita : StavObrazovky
    data object Prazdno : StavObrazovky
    data class Hotovo(val mesta: List<Mesto>, val mereni: List<Mereni> = emptyList()) : StavObrazovky
    data class Chyba(val zprava: String) : StavObrazovky
}

fun Double.jakoCelsia(): String = String.format(Locale.ROOT, "%.1f °C", this)

// Average temperature, null when there is nothing to average
fun List<Mereni>.prumernaTeplota(): Double? =
    if (isEmpty()) null else sumOf { it.teplota } / size

fun StavObrazovky.popis(): String = when (this) {
    StavObrazovky.Nacita -> "Načítám…"
    StavObrazovky.Prazdno -> "Zatím nemáte žádné město."
    is StavObrazovky.Hotovo -> {
        val prumer = mereni.prumernaTeplota()?.jakoCelsia() ?: "bez měření"
        "Měst: ${mesta.size} (${mesta.joinToString { it.nazev }}), průměr: $prumer"
    }
    is StavObrazovky.Chyba -> "Chyba: $zprava"
}

// Produces a new state, never mutates the old one
fun StavObrazovky.pridejMesto(mesto: Mesto): StavObrazovky = when (this) {
    is StavObrazovky.Hotovo -> copy(mesta = mesta + mesto)
    StavObrazovky.Prazdno, StavObrazovky.Nacita, is StavObrazovky.Chyba -> StavObrazovky.Hotovo(listOf(mesto))
}

fun StavObrazovky.pridejMereni(m: Mereni): StavObrazovky = when (this) {
    is StavObrazovky.Hotovo -> copy(mereni = mereni + m)
    StavObrazovky.Prazdno, StavObrazovky.Nacita, is StavObrazovky.Chyba -> this
}

fun main() {
    val zlin = Mesto(1, "Zlín", Souradnice(49.2265, 17.6707), pripnute = true)
    val brno = Mesto(2, "Brno", Souradnice(49.1951, 16.6068))
    val ted = LocalDateTime.of(2026, 10, 20, 18, 0)

    var stav: StavObrazovky = StavObrazovky.Nacita
    println("1: ${stav.popis()}")
    stav = StavObrazovky.Prazdno
    println("2: ${stav.popis()}")
    stav = stav.pridejMesto(zlin)
    println("3: ${stav.popis()}")
    stav = stav.pridejMesto(brno)
        .pridejMereni(Mereni(1, 12.4, ted))
        .pridejMereni(Mereni(2, 14.0, ted, poznamka = "slunečno"))
    println("4: ${stav.popis()}")
    println("5: ${StavObrazovky.Chyba("Bez připojení k internetu").popis()}")
}
