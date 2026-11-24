package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs

/**
 * Cities the user follows, in memory only. Temperatures are no longer here since lesson 11 —
 * MeteoRepository brings them from the network. Lesson 12 replaces this list with Room.
 */
object MestaZdroj {

    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
            Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
            Mesto(id = 3, nazev = "Ostrava", sirka = 49.8209, delka = 18.2625)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    /** Adds a city found by geocoding (bonus 11.3) — a bare name has no coordinates. */
    fun pridej(nalezene: NalezeneMesto) {
        _mesta.update { seznam ->
            // The same place picked twice is ignored (same name, practically the same coordinates).
            val uzJe = seznam.any { mesto ->
                mesto.nazev == nalezene.nazev &&
                    abs(mesto.sirka - nalezene.sirka) < 0.01 &&
                    abs(mesto.delka - nalezene.delka) < 0.01
            }
            if (uzJe) return@update seznam
            val noveId = (seznam.maxOfOrNull { mesto -> mesto.id } ?: 0) + 1
            seznam + Mesto(
                id = noveId,
                nazev = nalezene.nazev,
                sirka = nalezene.sirka,
                delka = nalezene.delka
            )
        }
    }

    fun podleId(id: Int): Mesto? = _mesta.value.firstOrNull { mesto -> mesto.id == id }
}
