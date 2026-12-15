package cz.utb.meteodenik.ui.provider

import android.content.ContentUris
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestaProviderKlient
import cz.utb.meteodenik.data.MestoZProvideru
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProviderTestUiState(
    val mesta: List<MestoZProvideru>? = null,   // null = nothing asked yet, empty = the query returned no rows
    val chyba: String? = null                   // text of the exception from the provider
)

// Knows only addresses; ContentResolver and Context stay in MestaProviderKlient.
@HiltViewModel
class ProviderTestViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProviderTestUiState())
    val uiState: StateFlow<ProviderTestUiState> = _uiState.asStateFlow()

    private var dotaz: Job? = null

    fun nactiVsechna() = zeptejSe(MestaKontrakt.URI_MESTA)

    fun nactiMesto(id: Long) = zeptejSe(ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, id))

    /** An address the provider does not know: it must answer with an exception, not with an empty list. */
    fun zkusNeznamouCestu() = zeptejSe(Uri.parse("content://${MestaKontrakt.AUTHORITY}/pocasi"))

    private fun zeptejSe(uri: Uri) {
        dotaz?.cancel()   // the last tap wins
        dotaz = viewModelScope.launch {
            _uiState.value = try {
                Log.d(TAG, "Type of $uri: ${klient.typ(uri)}")
                ProviderTestUiState(mesta = klient.precti(uri))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Query failed: $uri", e)
                ProviderTestUiState(chyba = e.message ?: e.toString())
            }
        }
    }

    private companion object {
        const val TAG = "Provider"
    }
}
