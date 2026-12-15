package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim

// Stateless card of one city: name, and below it temperature in the chosen unit with a weather description.
@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    jednotka: JednotkaTeploty,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pocasi = radek.pocasi
    val pocasiText = if (pocasi != null) teplotaAStav(pocasi, jednotka) else stringResource(R.string.teplota_chybi)
    val smazatPopis = stringResource(R.string.mesto_smazat_popis, radek.mesto.nazev)

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)   // clip before background, otherwise a square gets painted
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .semantics { contentDescription = radek.mesto.nazev },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = radek.mesto.nazev.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = radek.mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = pocasiText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // The screen reader says "Smazat město Zlín", not just "Smazat".
            TextButton(
                onClick = onSmazat,
                modifier = Modifier.semantics { contentDescription = smazatPopis }
            ) {
                Text(stringResource(R.string.mesto_smazat))
            }
        }
    }
}
