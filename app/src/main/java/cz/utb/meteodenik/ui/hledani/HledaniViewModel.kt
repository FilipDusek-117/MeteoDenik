package cz.utb.meteodenik.ui.hledani

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.NalezeneMesto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HledaniUiState(
    val hledany: String? = null,                    // query the result belongs to; null = nothing searched yet
    val navrhy: List<NalezeneMesto> = emptyList(),
    val chyba: DuvodSelhani? = null
)

/** Minimum query length; shorter text sends no request. */
const val MIN_DELKA_DOTAZU = 2

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)   // debounce, mapLatest
@HiltViewModel
class HledaniViewModel @Inject constructor(
    private val repository: MeteoRepository
) : ViewModel() {

    private var pridavani: Job? = null

    // Text of the field: private mutable, public read-only.
    private val _dotaz = MutableStateFlow("")
    val dotaz: StateFlow<String> = _dotaz.asStateFlow()

    // "Try again" must resend the same query, which distinctUntilChanged would otherwise swallow.
    private val opakovani = MutableStateFlow(0)

    val uiState: StateFlow<HledaniUiState> = _dotaz
        .debounce(400)                              // wait 400 ms after the last key press
        .map { it.trim() }
        .distinctUntilChanged()                     // "Zlín " and "Zlín" are the same query
        .filter { it.length >= MIN_DELKA_DOTAZU }   // no request for a single letter
        .combine(opakovani) { hledany, _ -> hledany }
        .mapLatest { hledany ->                     // a new query CANCELS the running one (incl. the HTTP call)
            when (val vysledek = repository.najdiMesta(hledany)) {
                is VysledekSite.Uspech -> HledaniUiState(hledany = hledany, navrhy = vysledek.data)
                is VysledekSite.Selhani -> HledaniUiState(hledany = hledany, chyba = vysledek.duvod)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HledaniUiState())

    fun onDotazZmenen(novy: String) {
        _dotaz.value = novy
    }

    fun zkusitZnovu() {
        opakovani.value++
    }

    /**
     * Writes the picked suggestion to the database; the list screen gets it from the Room Flow.
     * [poPridani] runs only after the write: navigating away first would clear this ViewModel
     * and cancel the insert. A second tap while writing is ignored (it would pop the back stack twice).
     */
    fun pridej(nalezene: NalezeneMesto, poPridani: () -> Unit) {
        if (pridavani?.isActive == true) return
        pridavani = viewModelScope.launch {
            repository.pridejMesto(nalezene)
            poPridani()
        }
    }
}
