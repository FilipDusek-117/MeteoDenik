package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// Exercise 7.6 — fixed version. Protocol: docs/lekce-07-debug.md
//
// Bug A: novyNazev was a plain local var -> now rememberSaveable state (survives rotation too).
// Bug B: padding before background        -> background first, inner padding after it.
// Bug C: items() without key               -> key = { it.id } (items are Mesto with a unique id).
// Bug D: hard-coded UI texts               -> all texts from strings.xml.
// Bonus: one stateful function was split into stateful RozbityMestaSeznam
//        and stateless RozbityMestaSeznamObsah, which can be previewed with any data.

private val rozbitaVychoziMesta = listOf(
    Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
    Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
    Mesto(id = 3, nazev = "Ostrava", sirka = 49.8209, delka = 18.2625),
    Mesto(id = 4, nazev = "Olomouc", sirka = 49.5938, delka = 17.2509)
)

@Composable
fun RozbityMestaSeznam(modifier: Modifier = Modifier) {
    // Fix A: tracked state. A plain `var` is reset on every recomposition and Compose
    // does not know it changed, so the field kept showing "" and Add read "" as well.
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var mesta by remember { mutableStateOf(rozbitaVychoziMesta) }
    // Bonus: expanded state hoisted out of the items, keyed by city id.
    var rozbalenaId by remember { mutableStateOf(emptySet<Int>()) }

    RozbityMestaSeznamObsah(
        mesta = mesta,
        novyNazev = novyNazev,
        rozbalenaId = rozbalenaId,
        onNovyNazevChange = { novyNazev = it },
        onPridat = {
            val nazev = novyNazev.trim()
            if (nazev.isNotEmpty()) {
                mesta = mesta + Mesto(
                    id = (mesta.maxOfOrNull { it.id } ?: 0) + 1,
                    nazev = nazev,
                    sirka = 0.0,   // exercise screen only: a typed name has no coordinates
                    delka = 0.0
                )
                novyNazev = ""
            }
        },
        onSmazat = { id ->
            mesta = mesta.filterNot { it.id == id }
            rozbalenaId = rozbalenaId - id
        },
        onPrepnoutRozbaleni = { id ->
            rozbalenaId = if (id in rozbalenaId) rozbalenaId - id else rozbalenaId + id
        },
        modifier = modifier
    )
}

@Composable
fun RozbityMestaSeznamObsah(
    mesta: List<Mesto>,
    novyNazev: String,
    rozbalenaId: Set<Int>,
    onNovyNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    onSmazat: (Int) -> Unit,
    onPrepnoutRozbaleni: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {

        OutlinedTextField(
            value = novyNazev,
            onValueChange = onNovyNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },   // Fix D
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = onPridat) {
            Text(stringResource(R.string.mesto_pridat))   // Fix D
        }

        Text(
            text = pluralStringResource(R.plurals.mesta_pocet, mesta.size, mesta.size),   // Fix D
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            // Fix B: modifiers apply in order. Outer gap -> rounded clip -> colour -> inner
            // padding, so the colour lies UNDER the inner padding and the text has room.
            modifier = Modifier
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Fix C: the key binds item identity to the city, not to its position in the list.
            items(items = mesta, key = { it.id }) { mesto ->
                val rozbaleno = mesto.id in rozbalenaId
                val smazatPopis = stringResource(R.string.mesto_smazat_popis, mesto.nazev)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPrepnoutRozbaleni(mesto.id) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = mesto.nazev, modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = { onSmazat(mesto.id) },
                                modifier = Modifier.semantics { contentDescription = smazatPopis }
                            ) {
                                Text(stringResource(R.string.mesto_smazat))   // Fix D
                            }
                        }
                        if (rozbaleno) {
                            Text(
                                text = stringResource(R.string.mesto_teplota_pozdeji),   // Fix D
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Opravený seznam — světlý", showBackground = true)
@Preview(name = "Opravený seznam — tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RozbityMestaSeznamObsahPreview() {
    MeteoDenikTheme {
        Surface {
            RozbityMestaSeznamObsah(
                mesta = rozbitaVychoziMesta,
                novyNazev = "",
                rozbalenaId = setOf(3),
                onNovyNazevChange = {},
                onPridat = {},
                onSmazat = {},
                onPrepnoutRozbaleni = {}
            )
        }
    }
}
