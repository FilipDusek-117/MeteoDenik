package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorieUiState())
    val uiState: StateFlow<HistorieUiState> = _uiState.asStateFlow()

    fun nactiHistorii() {
        viewModelScope.launch {   // runs on the main thread; the source switches threads by itself
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            Log.d(TAG, "ViewModel before: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie(HistorieZdroj.VYCHOZI_MESTO)
                _uiState.update { it.copy(nacitaSe = false, hodnoty = hodnoty) }
            } catch (e: CancellationException) {
                throw e   // must come first and go on, otherwise the cancelled coroutine keeps running
            } catch (e: Exception) {
                _uiState.update { it.copy(nacitaSe = false, chyba = e.message ?: e.toString()) }
            }
            // Must NOT appear when the ViewModel was cleared during loading.
            Log.d(TAG, "ViewModel after: ${Thread.currentThread().name}")
        }
    }

    private companion object {
        const val TAG = "Historie"
    }
}
