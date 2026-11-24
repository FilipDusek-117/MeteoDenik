package cz.utb.meteodenik.ui.hledani

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import cz.utb.meteodenik.model.NalezeneMesto
import cz.utb.meteodenik.ui.mesta.ChybovyRadek
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// Stateful wrapper: the only function of the screen that knows the ViewModel.
@Composable
fun HledaniObrazovka(
    onMestoPridano: () -> Unit,
    onZpet: () -> Unit,
    viewModel: HledaniViewModel = viewModel()
) {
    val dotaz by viewModel.dotaz.collectAsStateWithLifecycle()
    // Collecting is what starts the chain: with WhileSubscribed nothing runs without a subscriber.
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    HledaniObsah(
        dotaz = dotaz,
        stav = stav,
        onDotazZmenen = viewModel::onDotazZmenen,
        onZkusitZnovu = viewModel::zkusitZnovu,
        onNavrhVybran = { nalezene ->
            viewModel.pridej(nalezene)
            onMestoPridano()
        },
        onZpet = onZpet
    )
}

@Composable
private fun HledaniObsah(
    dotaz: String,
    stav: HledaniUiState,
    onDotazZmenen: (String) -> Unit,
    onZkusitZnovu: () -> Unit,
    onNavrhVybran: (NalezeneMesto) -> Unit,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val upraveny = dotaz.trim()
    val jeKratky = upraveny.length < MIN_DELKA_DOTAZU
    // The result belongs to an older text -> a request is pending (debounce or network).
    val ceka = !jeKratky && stav.hledany != upraveny

    Scaffold(modifier = modifier) { insety ->
        Column(modifier = Modifier.padding(insety).fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = stringResource(R.string.hledani_titulek),
                    style = MaterialTheme.typography.headlineSmall
                )
                OutlinedTextField(
                    value = dotaz,
                    onValueChange = onDotazZmenen,
                    label = { Text(stringResource(R.string.hledani_pole)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }

            if (ceka) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when {
                // Empty or one-letter text: no request and no stale suggestions.
                jeKratky -> Napoveda(text = stringResource(R.string.hledani_napoveda))
                ceka -> Unit
                stav.chyba != null -> ChybovyRadek(duvod = stav.chyba, onZkusitZnovu = onZkusitZnovu)
                stav.navrhy.isEmpty() -> Napoveda(text = stringResource(R.string.hledani_nic))
                else -> LazyColumn {
                    items(stav.navrhy) { nalezene ->
                        NavrhRadek(nalezene = nalezene, onClick = { onNavrhVybran(nalezene) })
                        HorizontalDivider()
                    }
                }
            }

            TextButton(onClick = onZpet, modifier = Modifier.padding(8.dp)) {
                Text(stringResource(R.string.zpet))
            }
        }
    }
}

@Composable
private fun NavrhRadek(nalezene: NalezeneMesto, onClick: () -> Unit) {
    // Region and country may be missing in the API response; show only what we have.
    val podrobnosti = listOfNotNull(nalezene.kraj, nalezene.stat).joinToString(", ")
    ListItem(
        headlineContent = { Text(nalezene.nazev) },
        supportingContent = if (podrobnosti.isNotEmpty()) {
            { Text(podrobnosti) }
        } else {
            null
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Composable
private fun Napoveda(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(16.dp)
    )
}

@Preview(name = "Hledání — návrhy", showBackground = true)
@Composable
private fun HledaniObsahPreview() {
    MeteoDenikTheme {
        HledaniObsah(
            dotaz = "olo",
            stav = HledaniUiState(
                hledany = "olo",
                navrhy = listOf(
                    NalezeneMesto("Olomouc", "Olomoucký kraj", "Česko", 49.5938, 17.2509),
                    NalezeneMesto("Olovnice", "Středočeský kraj", "Česko", 50.2350, 14.2440)
                )
            ),
            onDotazZmenen = {},
            onZkusitZnovu = {},
            onNavrhVybran = {},
            onZpet = {}
        )
    }
}

@Preview(name = "Hledání — chyba", showBackground = true)
@Composable
private fun HledaniObsahChybaPreview() {
    MeteoDenikTheme {
        HledaniObsah(
            dotaz = "olo",
            stav = HledaniUiState(hledany = "olo", chyba = DuvodSelhani.BEZ_PRIPOJENI),
            onDotazZmenen = {},
            onZkusitZnovu = {},
            onNavrhVybran = {},
            onZpet = {}
        )
    }
}
