package cz.utb.meteodenik.cv06.debug

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cz.utb.meteodenik.R

/**
 * Exercise 6.6 - fixed version of RozbitaPolohaKarta.
 * Bug 1 (manifest, android:exported) is fixed in AndroidManifest.xml.
 */
@Composable
fun OpravenaPolohaKarta() {
    val context = LocalContext.current
    var poloha by remember { mutableStateOf<Location?>(null) }

    // Bug 2 fix: the location is read only in the callback, after the user granted the permission
    val spoustec = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { povoleno ->
        if (povoleno) poloha = nactiPolohu(context)
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = {
            if (maOpravneni(context)) {
                poloha = nactiPolohu(context)
            } else {
                // launch() only shows the dialog and returns immediately - no result yet here
                spoustec.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }) {
            Text(stringResource(R.string.poloha_zjistit))
        }

        poloha?.let { p ->
            // Bug 3 fix: the string has %1$ and %2$, so both arguments must be passed
            Text(stringResource(R.string.poloha_souradnice, p.latitude, p.longitude))
        }
    }
}

private fun maOpravneni(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

private fun nactiPolohu(context: Context): Location? {
    // Check right before touching the protected API
    if (!maOpravneni(context)) return null
    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    return try {
        lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
    } catch (e: SecurityException) {
        null
    }
}
