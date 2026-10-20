package cz.utb.meteodenik.cv04.debug

import kotlinx.coroutines.runBlocking

// Fix 1: teplota moved into the primary constructor so equals() compares it
data class Mereni(val mesto: String, val teplota: Double = 0.0)

sealed interface Stav {
    data object Nacitam : Stav
    data class Hotovo(val data: List<Mereni>) : Stav
    data class Chyba(val zprava: String) : Stav
}

// Fix 3: member function removed, otherwise it always shadows the extension
class Formatovac

fun Formatovac.popis(m: Mereni): String = "${m.mesto}: ${m.teplota} °C"

// Fix 2: no else branch, every state has its own text
fun textStavu(stav: Stav): String = when (stav) {
    Stav.Nacitam -> "Načítám…"
    is Stav.Hotovo -> "Hotovo, záznamů: ${stav.data.size}"
    is Stav.Chyba -> "Chyba: ${stav.zprava}"
}

suspend fun stahni(): List<Mereni> {
    kotlinx.coroutines.delay(10)
    return listOf(Mereni("Zlín", teplota = 21.4))
}

// Fix 5: suspend function is called from a coroutine (runBlocking), not from plain main
fun main() = runBlocking {
    val a = Mereni("Zlín", teplota = 21.0)
    val b = Mereni("Zlín", teplota = -7.0)
    println("Jsou stejné? ${a == b}")
    val teploty = mapOf("Zlín" to 21.4)
    // Fix 4: missing key handled with ?: instead of !!
    println("Praha: ${teploty["Praha"] ?: "neznámá teplota"}")
    val data = stahni()
    println(textStavu(Stav.Hotovo(data)))
    println(Formatovac().popis(a))
}
