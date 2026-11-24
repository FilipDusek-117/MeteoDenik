package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.ChybovyRadek
import cz.utb.meteodenik.ui.mesta.popis
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Stateful wrapper. viewModel() must be called inside composable<Detail>,
// otherwise the SavedStateHandle has no navigation arguments.
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(
        stav = stav,
        onZkusitZnovu = { viewModel.nactiPocasi(vynutit = true) },
        onZpet = onZpet
    )
}

// Localized short date and time, e.g. "31.08.26 14:15" in Czech.
private val formatCasu: DateTimeFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)

@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZkusitZnovu: () -> Unit,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier) { insety ->
        Column(modifier = Modifier.padding(insety)) {
            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (stav.chyba != null) {
                ChybovyRadek(duvod = stav.chyba, onZkusitZnovu = onZkusitZnovu)
            }
            Column(modifier = Modifier.padding(16.dp)) {
                val mesto = stav.mesto
                if (mesto == null) {
                    // Unknown id (e.g. a wrong deep link)
                    Text(
                        text = stringResource(R.string.mesto_nenalezeno),
                        style = MaterialTheme.typography.headlineMedium
                    )
                } else {
                    Text(text = mesto.nazev, style = MaterialTheme.typography.headlineMedium)
                    PocasiPodrobne(pocasi = stav.pocasi)
                }
                Button(onClick = onZpet, modifier = Modifier.padding(top = 24.dp)) {
                    Text(stringResource(R.string.zpet))
                }
            }
        }
    }
}

@Composable
private fun PocasiPodrobne(pocasi: MeteoZaznam?) {
    if (pocasi == null) {
        Text(
            text = stringResource(R.string.teplota_chybi),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
        return
    }
    Text(
        text = stringResource(
            R.string.mesto_teplota_stav,
            pocasi.teplotaC,
            stringResource(pocasi.stav.popis())
        ),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 8.dp)
    )
    Text(
        text = stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 8.dp)
    )
    Text(
        text = stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH),
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        text = stringResource(R.string.detail_cas_mereni, pocasi.cas.format(formatCasu)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp)
    )
}

private val ukazkoveMesto = Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068)

@Preview(name = "Detail — počasí", showBackground = true)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = ukazkoveMesto,
                pocasi = MeteoZaznam(
                    cas = LocalDateTime.of(2026, 8, 31, 14, 15),
                    teplotaC = 24.3,
                    vlhkostProcent = 47,
                    rychlostVetruKmH = 11.5,
                    stav = StavPocasi.POLOJASNO
                )
            ),
            onZkusitZnovu = {},
            onZpet = {}
        )
    }
}

@Preview(name = "Detail — chyba", showBackground = true)
@Composable
private fun DetailObsahChybaPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(mesto = ukazkoveMesto, chyba = DuvodSelhani.SERVER_NEODPOVIDA),
            onZkusitZnovu = {},
            onZpet = {}
        )
    }
}

@Preview(name = "Detail — neexistující město", showBackground = true)
@Composable
private fun DetailObsahNenalezenoPreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(mesto = null), onZkusitZnovu = {}, onZpet = {})
    }
}
