package cz.utb.meteodenik.ui.provider

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.MestoZProvideru
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

private const val UKAZKOVE_ID = 2L

// Stateful wrapper: the only function of the screen that knows the ViewModel.
@Composable
fun ProviderTestObrazovka(
    onZpet: () -> Unit,
    viewModel: ProviderTestViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    ProviderTestObsah(
        stav = stav,
        onVsechna = viewModel::nactiVsechna,
        onJedno = { viewModel.nactiMesto(UKAZKOVE_ID) },
        onNeznama = viewModel::zkusNeznamouCestu,
        onZpet = onZpet
    )
}

@Composable
private fun ProviderTestObsah(
    stav: ProviderTestUiState,
    onVsechna: () -> Unit,
    onJedno: () -> Unit,
    onNeznama: () -> Unit,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier) { insety ->
        Column(
            modifier = Modifier
                .padding(insety)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.provider_titulek),
                style = MaterialTheme.typography.headlineSmall
            )
            Button(onClick = onVsechna, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.provider_vsechna))
            }
            Button(onClick = onJedno, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.provider_jedno, UKAZKOVE_ID))
            }
            Button(onClick = onNeznama, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.provider_neznama))
            }
            Vysledek(stav)
            TextButton(onClick = onZpet) {
                Text(stringResource(R.string.zpet))
            }
        }
    }
}

@Composable
private fun Vysledek(stav: ProviderTestUiState) {
    when {
        stav.chyba != null -> Text(
            text = stav.chyba,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        stav.mesta == null -> Unit   // no button tapped yet
        stav.mesta.isEmpty() -> Text(stringResource(R.string.provider_prazdno))
        else -> Column {
            stav.mesta.forEach { mesto ->
                Text(text = radek(mesto), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

/** "1: Zlín (12,5 °C)" or "1: Zlín (bez měření)". */
@Composable
private fun radek(mesto: MestoZProvideru): String =
    if (mesto.teplota != null) {
        stringResource(R.string.provider_radek, mesto.id, mesto.nazev, mesto.teplota)
    } else {
        stringResource(R.string.provider_radek_bez_mereni, mesto.id, mesto.nazev)
    }

@Preview(name = "Provider — města", showBackground = true)
@Composable
private fun ProviderTestObsahPreview() {
    MeteoDenikTheme {
        ProviderTestObsah(
            stav = ProviderTestUiState(
                mesta = listOf(MestoZProvideru(2, "Brno", 14.2), MestoZProvideru(3, "Ostrava", null))
            ),
            onVsechna = {}, onJedno = {}, onNeznama = {}, onZpet = {}
        )
    }
}

@Preview(name = "Provider — neznámá cesta", showBackground = true)
@Composable
private fun ProviderTestObsahChybaPreview() {
    MeteoDenikTheme {
        ProviderTestObsah(
            stav = ProviderTestUiState(
                chyba = "Neznámé URI: content://cz.utb.meteodenik.provider/pocasi (kód -1)"
            ),
            onVsechna = {}, onJedno = {}, onNeznama = {}, onZpet = {}
        )
    }
}
