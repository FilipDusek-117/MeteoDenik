package cz.utb.meteodenik.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

private const val TAG = "Poloha"

// Coarse is enough: ~3 km² accuracy identifies the city, fine (~50 m) would be overreach
private const val OPRAVNENI_POLOHA = Manifest.permission.ACCESS_COARSE_LOCATION

// Four states instead of a Boolean: "not asked yet" and "denied for good" need different UI
enum class StavOpravneni { NEZNAMY, ODMITNUTO, ODMITNUTO_NATRVALO, UDELENO }

data class Souradnice(val sirka: Double, val delka: Double)

private fun maOpravneni(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA) ==
        PackageManager.PERMISSION_GRANTED

/**
 * Reads the last known network location without Google Play services.
 * The permission is checked right before every read, because the user can revoke it any time.
 * Returns null when there is no permission or the device has no fix yet.
 */
private fun nactiPosledniPolohu(context: Context): Souradnice? {
    if (!maOpravneni(context)) return null
    val locationManager = context.getSystemService(LocationManager::class.java) ?: return null
    return try {
        locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?.let { Souradnice(it.latitude, it.longitude) }
    } catch (e: SecurityException) {
        // Permission revoked between the check and the read
        Log.w(TAG, "Location permission lost before reading", e)
        null
    }
}

@Composable
fun PolohaKarta(
    modifier: Modifier = Modifier,
    onPolohaPovolena: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = LocalActivity.current // shouldShowRequestPermissionRationale needs an Activity

    // Initial state comes from a check, not a guess: the user may have granted it last time.
    // ODMITNUTO_NATRVALO is never set here - at start shouldShowRequestPermissionRationale
    // returns false both for "never asked" and "denied for good", so it cannot tell them apart.
    var stav by remember {
        mutableStateOf(
            if (maOpravneni(context)) StavOpravneni.UDELENO else StavOpravneni.NEZNAMY
        )
    }
    var zobrazitVysvetleni by remember { mutableStateOf(false) }
    var souradnice by remember { mutableStateOf<Souradnice?>(null) }

    // Created during composition (never inside onClick) so the result survives activity recreation
    val spoustec = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { povoleno ->
        // Order matters: success -> "may still ask" -> the rest is a permanent denial.
        // Only right after a refusal does false from shouldShow... reliably mean "denied for good".
        stav = when {
            povoleno -> StavOpravneni.UDELENO
            activity != null && ActivityCompat
                .shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA)
                -> StavOpravneni.ODMITNUTO
            else -> StavOpravneni.ODMITNUTO_NATRVALO
        }
        if (povoleno) onPolohaPovolena()
    }

    // Read the location whenever the card enters the granted state
    LaunchedEffect(stav) {
        if (stav == StavOpravneni.UDELENO) souradnice = nactiPosledniPolohu(context)
    }

    // Returning from Settings: the launcher callback is not called, so re-check on every ON_RESUME
    val aktualniOnPolohaPovolena by rememberUpdatedState(onPolohaPovolena)
    PriKazdemNavratu {
        val mame = maOpravneni(context)
        if (mame && stav != StavOpravneni.UDELENO) {
            stav = StavOpravneni.UDELENO
            zobrazitVysvetleni = false
            aktualniOnPolohaPovolena()
        } else if (mame) {
            souradnice = nactiPosledniPolohu(context)
        } else if (stav == StavOpravneni.UDELENO) {
            // Revoked in Settings meanwhile
            stav = StavOpravneni.NEZNAMY
            souradnice = null
        }
    }

    PolohaKartaObsah(
        stav = stav,
        zobrazitVysvetleni = zobrazitVysvetleni,
        souradnice = souradnice,
        onZjistit = {
            val potrebaVysvetlit = activity != null && ActivityCompat
                .shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA)
            // Rationale goes BEFORE the dialog, not after the refusal
            if (potrebaVysvetlit) zobrazitVysvetleni = true
            else spoustec.launch(OPRAVNENI_POLOHA)
        },
        onPokracovat = {
            zobrazitVysvetleni = false
            spoustec.launch(OPRAVNENI_POLOHA)
        },
        onNacistZnovu = { souradnice = nactiPosledniPolohu(context) },
        onOtevritNastaveni = {
            // This app's own page in Settings, not the generic app list
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
            )
        },
        modifier = modifier
    )
}

@Composable
private fun PriKazdemNavratu(akce: () -> Unit) {
    val aktualniAkce by rememberUpdatedState(akce)
    // ComponentActivity is a LifecycleOwner, no extra library needed
    val lifecycle = (LocalActivity.current as? LifecycleOwner)?.lifecycle
    DisposableEffect(lifecycle) {
        val pozorovatel = LifecycleEventObserver { _, udalost ->
            if (udalost == Lifecycle.Event.ON_RESUME) aktualniAkce()
        }
        lifecycle?.addObserver(pozorovatel)
        onDispose { lifecycle?.removeObserver(pozorovatel) }
    }
}

@Composable
fun PolohaKartaObsah(
    stav: StavOpravneni,
    zobrazitVysvetleni: Boolean,
    souradnice: Souradnice?,
    onZjistit: () -> Unit,
    onPokracovat: () -> Unit,
    onNacistZnovu: () -> Unit,
    onOtevritNastaveni: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.poloha_titulek),
                style = MaterialTheme.typography.titleMedium
            )
            when (stav) {
                StavOpravneni.UDELENO -> {
                    Text(text = stringResource(R.string.poloha_povolena))
                    Text(
                        text = if (souradnice != null) {
                            stringResource(
                                R.string.poloha_souradnice,
                                souradnice.sirka,
                                souradnice.delka
                            )
                        } else {
                            // No fix yet (emulator without geo fix, phone in the underground)
                            stringResource(R.string.poloha_neznama)
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedButton(onClick = onNacistZnovu) {
                        Text(text = stringResource(R.string.poloha_nacist_znovu))
                    }
                }

                StavOpravneni.ODMITNUTO_NATRVALO -> {
                    Text(
                        text = stringResource(R.string.poloha_bez_opravneni),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    // Settings button only here: it is the only remaining way
                    Button(onClick = onOtevritNastaveni) {
                        Text(text = stringResource(R.string.otevrit_nastaveni))
                    }
                }

                StavOpravneni.NEZNAMY, StavOpravneni.ODMITNUTO -> if (zobrazitVysvetleni) {
                    Text(text = stringResource(R.string.poloha_vysvetleni))
                    Button(onClick = onPokracovat) {
                        Text(text = stringResource(R.string.poloha_pokracovat))
                    }
                } else {
                    Button(onClick = onZjistit) {
                        Text(text = stringResource(R.string.poloha_zjistit))
                    }
                }
            }
            // Debug line so the four states are distinguishable on screenshots
            Text(
                text = stringResource(R.string.poloha_stav, stav.name),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Preview(name = "Světlá", showBackground = true, locale = "cs")
@Preview(
    name = "Tmavá",
    showBackground = true,
    locale = "cs",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(name = "Anglicky", showBackground = true, locale = "en")
@Composable
private fun PolohaKartaPreview() {
    MeteoDenikTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StavOpravneni.entries.forEach { stav ->
                    PolohaKartaObsah(
                        stav = stav,
                        zobrazitVysvetleni = stav == StavOpravneni.ODMITNUTO,
                        souradnice = Souradnice(49.2265, 17.6683),
                        onZjistit = {},
                        onPokracovat = {},
                        onNacistZnovu = {},
                        onOtevritNastaveni = {}
                    )
                }
            }
        }
    }
}
