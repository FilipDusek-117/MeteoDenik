package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.HistorieZdroj
import cz.utb.meteodenik.prace.Planovac
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// Scheduling needs a Context, which must not be kept in a ViewModel, so it is done from the composable.
@Composable
fun PlanovaniSekce() {
    val context = LocalContext.current
    // remember: a new Flow on every recomposition would restart the collection each time.
    val ulohy by remember(context) {
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    PlanovaniObsah(
        // Periodic work never ends in SUCCEEDED: after each run it returns to ENQUEUED.
        stavUlohy = ulohy.firstOrNull()?.state?.name,
        onNaplanovatAktualizaci = { Planovac.naplanujDenniAktualizaci(context) },
        onAktualizovatHned = { Planovac.aktualizujHned(context) },
        onNaplanovatHistorii = { Planovac.naplanujHistorii(context, HistorieZdroj.VYCHOZI_MESTO) }
    )
}

/** [stavUlohy] is the WorkInfo.State name of the history work, null = not scheduled. */
@Composable
private fun PlanovaniObsah(
    stavUlohy: String?,
    onNaplanovatAktualizaci: () -> Unit,
    onAktualizovatHned: () -> Unit,
    onNaplanovatHistorii: () -> Unit,
    modifier: Modifier = Modifier
) {
    val naplanovatPocasiPopis = stringResource(R.string.akce_naplanovat_aktualizaci)
    val obnovitPopis = stringResource(R.string.akce_aktualizovat_hned)
    val naplanovatHistoriiPopis = stringResource(R.string.akce_naplanovat_historii)

    OutlinedCard(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            // The short labels repeat, so the screen reader gets the full ones.
            RadekAkci(titulek = stringResource(R.string.sekce_pocasi)) {
                FilledTonalButton(
                    onClick = onNaplanovatAktualizaci,
                    modifier = Modifier.semantics { contentDescription = naplanovatPocasiPopis }
                ) {
                    Text(stringResource(R.string.akce_naplanovat))
                }
                FilledTonalButton(
                    onClick = onAktualizovatHned,
                    modifier = Modifier.semantics { contentDescription = obnovitPopis }
                ) {
                    Text(stringResource(R.string.akce_obnovit_hned))
                }
            }
            RadekAkci(titulek = stringResource(R.string.sekce_historie, HistorieZdroj.VYCHOZI_MESTO)) {
                FilledTonalButton(
                    onClick = onNaplanovatHistorii,
                    modifier = Modifier.semantics { contentDescription = naplanovatHistoriiPopis }
                ) {
                    Text(stringResource(R.string.akce_naplanovat))
                }
            }
            Text(
                text = stringResource(
                    R.string.stav_ulohy,
                    stavUlohy ?: stringResource(R.string.stav_ulohy_nenaplanovano)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Title on the left, its buttons on the right. Shared by both lesson 09 cards. */
@Composable
internal fun RadekAkci(titulek: String, tlacitka: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulek,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)   // pushes the buttons to the right edge
        )
        tlacitka()
    }
}

@Preview(name = "Plánování", showBackground = true)
@Composable
private fun PlanovaniObsahPreview() {
    MeteoDenikTheme {
        PlanovaniObsah(
            stavUlohy = "ENQUEUED",
            onNaplanovatAktualizaci = {},
            onAktualizovatHned = {},
            onNaplanovatHistorii = {}
        )
    }
}
