package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

// Stateful wrapper: the only function of the screen that knows the ViewModel.
@OptIn(ExperimentalMaterial3Api::class)   // TopAppBar
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    onPridatMesto: () -> Unit,
    onProviderTest: () -> Unit,
    viewModel: MestaViewModel = hiltViewModel()   // Hilt builds it with its dependencies; survives rotation
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mesta_titulek)) },
                actions = {
                    TextButton(onClick = onProviderTest) {
                        Text(stringResource(R.string.akce_provider))
                    }
                    TlacitkoUlozitCsv(mesta = stav.mesta)
                    TlacitkoExportCsv(mesta = stav.mesta)
                }
            )
        }
    ) { insety ->
        Column(modifier = Modifier.padding(insety)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onPridatMesto) {
                    Text(stringResource(R.string.akce_pridat_mesto))
                }
                // Only a write to DataStore; the list is recomputed by combine, nothing is downloaded.
                TextButton(onClick = viewModel::prepniJednotku) {
                    Text(stringResource(R.string.prepnout_jednotky))
                }
                TextButton(onClick = viewModel::obnov) {
                    Text(stringResource(R.string.akce_obnovit))
                }
            }
            PlanovaniSekce()
            HistorieSekce()   // has its own ViewModel and state, independent of MestaUiState
            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = viewModel::obnov,
                onMestoKliknuto = onMestoKliknuto,   // the opened city travels in the route Detail(mestoId)
                onSmazat = viewModel::smazMesto
            )
        }
    }
}
