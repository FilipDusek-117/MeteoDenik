package cz.utb.meteodenik.ui

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ZaznamUlozenReceiver
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun SeznamMestObrazovka() {
    // Activity context is required for startActivity (applicationContext would need FLAG_ACTIVITY_NEW_TASK)
    val context = LocalContext.current

    Scaffold { insety ->
        Column(
            modifier = Modifier.padding(insety).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val pocet = UKAZKOVA_MESTA.size
            Text(
                // count is passed twice: once to pick the plural form, once as the %1$d argument
                text = stringResource(
                    R.string.seznam_titulek_pocet,
                    pluralStringResource(R.plurals.pocet_zaznamu, pocet, pocet)
                ),
                style = MaterialTheme.typography.headlineSmall
            )

            PolohaKarta(onPolohaPovolena = {})

            UKAZKOVA_MESTA.forEach { mesto ->
                RadekMesta(
                    mesto = mesto,
                    onClick = {
                        val intent = Intent(context, DetailMestaActivity::class.java).apply {
                            putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                            putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplota)
                        }
                        context.startActivity(intent)
                    }
                )
            }

            Button(onClick = {
                // setPackage limits delivery to our own app
                context.sendBroadcast(
                    Intent(ZaznamUlozenReceiver.ACTION_ZAZNAM_ULOZEN).apply {
                        setPackage(context.packageName)
                        putExtra(ZaznamUlozenReceiver.EXTRA_MESTO, "Zlín")
                    }
                )
            }) {
                Text(stringResource(R.string.poslat_zpravu))
            }
        }
    }
}

/** City row coloured through the Compose theme (the way used in the app). */
@Composable
private fun RadekMesta(mesto: Mesto, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            // clickable before padding: the whole row incl. its margin is tappable
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(mesto.nazev, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = stringResource(R.string.teplota_format, mesto.teplota),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

/**
 * Exercise 6.3: the same row coloured through the resource qualifier
 * (values/colors.xml vs values-night/colors.xml). Kept only for the comparison previews below.
 */
@Composable
private fun RadekMestaPresZdroje(mesto: Mesto) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(R.color.pozadi_karty))
            .padding(16.dp)
    ) {
        Text(mesto.nazev)
        Text(
            text = stringResource(R.string.teplota_format, mesto.teplota),
            color = colorResource(R.color.text_zvyrazneni),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Preview(name = "Den", showBackground = true, locale = "cs", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Noc", showBackground = true, locale = "cs", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RadekMestaPorovnaniPreview() {
    MeteoDenikTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RadekMesta(mesto = UKAZKOVA_MESTA.first(), onClick = {})
                RadekMestaPresZdroje(mesto = UKAZKOVA_MESTA.first())
            }
        }
    }
}
