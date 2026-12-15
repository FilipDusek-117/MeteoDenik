package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.HistorieZdroj
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// Stateful wrapper: the only function of the section that knows the ViewModel.
@Composable
fun HistorieSekce(viewModel: HistorieViewModel = hiltViewModel()) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    HistorieObsah(stav = stav, onNacist = viewModel::nactiHistorii)
}

@Composable
private fun HistorieObsah(
    stav: HistorieUiState,
    onNacist: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            RadekAkci(titulek = stringResource(R.string.sekce_historie, HistorieZdroj.VYCHOZI_MESTO)) {
                // Disabled while loading, so two loads can never race each other.
                Button(onClick = onNacist, enabled = !stav.nacitaSe) {
                    Text(stringResource(R.string.akce_nacti_historii))
                }
            }
            when {
                stav.nacitaSe -> LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
                stav.chyba != null -> Text(
                    text = stringResource(R.string.historie_chyba, stav.chyba),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                // One equally wide column per day.
                stav.hodnoty.isNotEmpty() -> Row(modifier = Modifier.fillMaxWidth()) {
                    stav.hodnoty.forEach { teplota ->
                        Text(
                            text = stringResource(R.string.historie_teplota, teplota),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Historie — načítání", showBackground = true)
@Composable
private fun HistorieObsahNacitaniPreview() {
    MeteoDenikTheme {
        HistorieObsah(stav = HistorieUiState(nacitaSe = true), onNacist = {})
    }
}

@Preview(name = "Historie — úspěch", showBackground = true)
@Composable
private fun HistorieObsahUspechPreview() {
    MeteoDenikTheme {
        HistorieObsah(
            stav = HistorieUiState(hodnoty = listOf(12.4, 8.1, -3.0, 0.5, 21.7, 17.2, 9.9)),
            onNacist = {}
        )
    }
}

@Preview(name = "Historie — chyba", showBackground = true)
@Composable
private fun HistorieObsahChybaPreview() {
    MeteoDenikTheme {
        HistorieObsah(stav = HistorieUiState(chyba = "Historie není k dispozici"), onNacist = {})
    }
}
