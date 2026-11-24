package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Selected id survives rotation (ViewModel) and process death (SavedStateHandle).
    private val vybraneMestoId: StateFlow<Int?> =
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)

    private val jeDuplikat = MutableStateFlow(false)

    // Explicit type: the UI must not be able to write into the state.
    val uiState: StateFlow<MestaUiState> =
        combine(MestaZdroj.mesta, vybraneMestoId, jeDuplikat) { seznam, vybraneId, duplikat ->
            MestaUiState(mesta = seznam, vybraneMestoId = vybraneId, jeDuplikat = duplikat)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MestaUiState(mesta = MestaZdroj.mesta.value)
        )

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    /** Returns true when the city was added, so the UI knows it may clear the text field. */
    fun pridejMesto(nazev: String): Boolean {
        val upraveny = nazev.trim()
        if (upraveny.isEmpty()) return false   // empty or whitespace-only input is ignored
        if (MestaZdroj.obsahuje(upraveny)) {
            jeDuplikat.value = true
            return false
        }
        MestaZdroj.pridej(upraveny)
        return true
    }

    fun zrusChybu() {
        jeDuplikat.value = false   // user started editing -> the error is no longer relevant
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (vybraneMestoId.value == id) savedStateHandle[KLIC_VYBRANE_MESTO] = null
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared")   // must NOT appear after a rotation
    }
}
