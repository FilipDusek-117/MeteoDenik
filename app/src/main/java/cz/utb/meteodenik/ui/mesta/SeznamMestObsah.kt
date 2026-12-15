package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime

// Stateless content of the list: loading indicator, error row and the list itself.
// The three states are not exclusive: while refreshing (or offline), the last data from the database
// stay visible under the indicator or the error row.
@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    onZkusitZnovu: () -> Unit,
    onMestoKliknuto: (Int) -> Unit,
    onSmazat: (Mesto) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (stav.nacitaSe) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        if (stav.chyba != null) {
            ChybovyRadek(duvod = stav.chyba, onZkusitZnovu = onZkusitZnovu)
        }
        if (!stav.nacitaSe && stav.mesta.isEmpty()) {
            Text(
                text = stringResource(R.string.mesta_prazdno),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(stav.mesta, key = { it.mesto.id }) { radek ->
                MestoKarta(
                    radek = radek,
                    jednotka = stav.jednotka,
                    onSmazat = { onSmazat(radek.mesto) },
                    modifier = Modifier.clickable { onMestoKliknuto(radek.mesto.id) }
                )
            }
        }
    }
}

/** Error text from strings.xml plus a retry action — an error without an action is just helplessness. */
@Composable
fun ChybovyRadek(
    duvod: DuvodSelhani,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(duvod.textProUzivatele()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Button(onClick = onZkusitZnovu) {
            Text(stringResource(R.string.akce_zkusit_znovu))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Previews of the three states
// ---------------------------------------------------------------------------------------------

private val ukazkoveRadky = listOf(
    MestoSPocasim(
        Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
        MeteoZaznam(LocalDateTime.of(2026, 8, 31, 14, 15), 24.3, 47, 11.5, StavPocasi.POLOJASNO)
    ),
    MestoSPocasim(
        Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
        MeteoZaznam(LocalDateTime.of(2026, 8, 31, 14, 15), 25.1, 40, 8.0, StavPocasi.JASNO)
    ),
    MestoSPocasim(Mesto(id = 3, nazev = "Ostrava", sirka = 49.8209, delka = 18.2625))
)

@Preview(name = "Načítání", showBackground = true)
@Composable
private fun SeznamMestObsahNacitaniPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkoveRadky.map { it.copy(pocasi = null) }, nacitaSe = true),
            onZkusitZnovu = {},
            onMestoKliknuto = {},
            onSmazat = {}
        )
    }
}

@Preview(name = "Úspěch", showBackground = true)
@Preview(name = "Úspěch — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahUspechPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkoveRadky),
            onZkusitZnovu = {},
            onMestoKliknuto = {},
            onSmazat = {}
        )
    }
}

// Offline after a restart: last data from the database (in °F) plus the reason the refresh failed.
@Preview(name = "Chyba", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = ukazkoveRadky,
                jednotka = JednotkaTeploty.FAHRENHEIT,
                chyba = DuvodSelhani.BEZ_PRIPOJENI
            ),
            onZkusitZnovu = {},
            onMestoKliknuto = {},
            onSmazat = {}
        )
    }
}
