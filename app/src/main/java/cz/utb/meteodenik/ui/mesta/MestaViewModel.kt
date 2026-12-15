package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.Mesto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,   // an interface: a fake can be passed in a test
    private val nastaveni: Nastaveni
) : ViewModel() {

    /** State that does not belong to the database: is a refresh running? did it fail? */
    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    private var obnova: Job? = null

    // Three independent sources -> one immutable state. The list is never edited here:
    // after every write Room emits a new one by itself.
    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),   // Room
        nastaveni.jednotka,         // DataStore
        stavAkce                    // memory
    ) { mesta, jednotka, akce ->
        MestaUiState(mesta = mesta, jednotka = jednotka, nacitaSe = akce.nacitaSe, chyba = akce.chyba)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),   // survives rotation, stops in the background
        initialValue = MestaUiState(nacitaSe = true)
    )

    init {
        obnov()

        // A city added on the search screen has no measurement yet: refresh when such a city appears.
        // The first value is skipped (obnov() above covers the start); distinctUntilChanged prevents
        // a loop when the refresh fails offline and the set stays the same.
        viewModelScope.launch {
            repository.sledujMesta()
                .map { seznam -> seznam.filter { it.pocasi == null }.map { it.mesto.id }.toSet() }
                .distinctUntilChanged()
                .drop(1)
                .filter { bezDat -> bezDat.isNotEmpty() }
                .collect { obnov() }
        }
    }

    /** Downloads into the database. It returns no data — those come to the UI from Room. */
    fun obnov() {
        obnova?.cancel()   // a second tap restarts the refresh instead of running two in parallel
        obnova = viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null) }
            val chyba = repository.obnovPocasi()
            stavAkce.update { it.copy(nacitaSe = false, chyba = chyba) }
        }
    }

    fun prepniJednotku() {
        viewModelScope.launch {
            // Read from the source, not from uiState.value: without a subscriber that is only the initial value.
            val nova = when (nastaveni.jednotka.first()) {
                JednotkaTeploty.CELSIUS -> JednotkaTeploty.FAHRENHEIT
                JednotkaTeploty.FAHRENHEIT -> JednotkaTeploty.CELSIUS
            }
            nastaveni.nastavJednotku(nova)
        }
    }

    fun smazMesto(mesto: Mesto) {
        viewModelScope.launch { repository.smazMesto(mesto) }   // the list updates itself via the Flow
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared")   // must NOT appear after a rotation
    }
}
