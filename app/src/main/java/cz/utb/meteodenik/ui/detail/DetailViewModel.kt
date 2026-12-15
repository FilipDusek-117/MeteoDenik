package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.navigace.Detail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DetailUiState(
    val nacteno: Boolean = false,      // false until the first answer from the database
    val mesto: Mesto? = null,          // null after loading = no city with this id
    val pocasi: MeteoZaznam? = null,   // null = no measurement yet
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,   // provided by Hilt, incl. navigation arguments
    repository: MeteoRepository,
    nastaveni: Nastaveni
) : ViewModel() {

    // Navigation arguments are part of this destination's SavedStateHandle,
    // so they survive rotation and process death without extra work.
    private val argumenty: Detail = savedStateHandle.toRoute()

    // The same pattern as MestaViewModel: read from Room only, the network does not belong here.
    val uiState: StateFlow<DetailUiState> = combine(
        repository.sledujMesta(),
        nastaveni.jednotka
    ) { seznam, jednotka ->
        val radek = seznam.firstOrNull { it.mesto.id == argumenty.mestoId }
        DetailUiState(nacteno = true, mesto = radek?.mesto, pocasi = radek?.pocasi, jednotka = jednotka)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())
}
