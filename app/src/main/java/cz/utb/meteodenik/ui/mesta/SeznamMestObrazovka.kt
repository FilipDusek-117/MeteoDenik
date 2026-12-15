package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

// Stateful wrapper: the only function of the screen that knows the ViewModel.
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    onPridatMesto: () -> Unit,
    viewModel: MestaViewModel = hiltViewModel()   // Hilt builds it with its dependencies; survives rotation
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold { insety ->
        Column(modifier = Modifier.padding(insety)) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp)) {
                Text(
                    text = stringResource(R.string.mesta_titulek),
                    style = MaterialTheme.typography.headlineSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
