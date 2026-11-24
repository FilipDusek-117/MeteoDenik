package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DetailUiState(val mesto: Mesto? = null)   // null = no city with this id

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Navigation arguments are part of this destination's SavedStateHandle,
    // so they survive rotation and process death without extra work.
    private val argumenty: Detail = savedStateHandle.toRoute()

    val uiState: StateFlow<DetailUiState> =
        MestaZdroj.mesta
            .map { seznam -> DetailUiState(mesto = seznam.firstOrNull { it.id == argumenty.mestoId }) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId))
            )
}
