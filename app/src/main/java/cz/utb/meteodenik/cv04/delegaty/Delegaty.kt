package cz.utb.meteodenik.cv04.delegaty

import kotlin.reflect.KProperty

class HlidanyText(pocatecni: String) {
    private var hodnota: String = zkontroluj(pocatecni, "počáteční hodnota")

    operator fun getValue(thisRef: Any?, property: KProperty<*>): String {
        println("čtu ${property.name}")
        return hodnota
    }

    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: String) {
        println("zapisuji ${property.name} = \"$value\"")
        hodnota = zkontroluj(value, property.name)
    }

    private fun zkontroluj(text: String, nazev: String): String {
        val oriznuty = text.trim()
        require(oriznuty.isNotEmpty()) { "Vlastnost '$nazev' nesmí být prázdná." }
        return oriznuty
    }
}

class Nastaveni {
    var jednotka: String by HlidanyText("°C")
    var vychoziMesto: String by HlidanyText("Zlín")

    val nazevZarizeni: String by lazy {
        println("počítám nazevZarizeni…")
        "Pixel (emulátor)"
    }
}

fun main() {
    val n = Nastaveni()
    println("Jednotka: ${n.jednotka}")
    n.vychoziMesto = "  Brno  "
    println("Výchozí město: [${n.vychoziMesto}]")
    try {
        n.jednotka = "   "
    } catch (e: IllegalArgumentException) {
        println("Odmítnuto: ${e.message}")
    }
    println("Jednotka po odmítnutí: ${n.jednotka}")
    println("Zařízení: ${n.nazevZarizeni}")
    println("Zařízení podruhé: ${n.nazevZarizeni}")
}
