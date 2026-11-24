package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.MeteoZaznam
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Temporarily via a global singleton. Hilt injects it through the constructor in lesson 12.
    private val repository: MeteoRepository = Repozitare.meteo

    // MutableStateFlow instead of combine(...).stateIn(...): network results are written into it.
    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = emptyList(),   // filled from MestaZdroj in init
            vybraneMestoId = savedStateHandle.get<Int>(KLIC_VYBRANE_MESTO)
        )
    )
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        // Watch the followed cities, not just read them once: a city added on the search screen
        // must appear here. StateFlow emits its current value first, so this also does the initial load.
        viewModelScope.launch {
            MestaZdroj.mesta.collect { seznam ->
                _uiState.update { stav ->
                    val dosavadni = stav.mesta.associateBy { it.mesto.id }
                    stav.copy(mesta = seznam.map { mesto -> dosavadni[mesto.id] ?: MestoSPocasim(mesto) })
                }
                obnov()   // not forced: cities already in the cache cost no request
            }
        }
    }

    // Selected id survives rotation (ViewModel) and process death (SavedStateHandle).
    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
        _uiState.update { it.copy(vybraneMestoId = id) }
    }

    /** Loads weather for all cities. [vynutit] = explicit user gesture, bypasses the cache. */
    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                var prvniChyba: DuvodSelhani? = null
                val nactene = mutableMapOf<Int, MeteoZaznam>()
                for (radek in _uiState.value.mesta) {
                    when (val vysledek = repository.aktualniPocasi(radek.mesto, vynutit)) {
                        is VysledekSite.Uspech -> nactene[radek.mesto.id] = vysledek.data
                        is VysledekSite.Selhani -> if (prvniChyba == null) prvniChyba = vysledek.duvod
                    }
                }
                // Merge by id into the CURRENT list: a city added meanwhile must not be lost,
                // and on failure the already loaded data stay visible.
                _uiState.update { stav ->
                    stav.copy(
                        mesta = stav.mesta.map { radek ->
                            nactene[radek.mesto.id]?.let { radek.copy(pocasi = it) } ?: radek
                        },
                        chyba = prvniChyba
                    )
                }
            } finally {
                // Runs on success, on failure and on cancellation: the indicator never spins forever.
                _uiState.update { it.copy(nacitaSe = false) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared")   // must NOT appear after a rotation
    }
}
