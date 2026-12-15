package cz.utb.meteodenik.ui.mesta

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.CsvExport
import cz.utb.meteodenik.model.MestoSPocasim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Saves the CSV to a folder the user picks in the system dialog. No storage permission is needed:
// the app gets access only to the one document that the user created there.
@Composable
fun TlacitkoUlozitCsv(mesta: List<MestoSPocasim>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val vyberCile = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { cil ->
        if (cil != null) {   // null = the user closed the dialog
            scope.launch {
                val ulozeno = withContext(Dispatchers.IO) {
                    runCatching { CsvExport.zkopirujDo(context, cil) }
                        .onFailure { Log.w("CsvExport", "Saving failed", it) }
                        .isSuccess
                }
                val zprava = if (ulozeno) R.string.export_ulozen else R.string.export_selhal
                Toast.makeText(context, zprava, Toast.LENGTH_SHORT).show()
            }
        }
    }

    IconButton(
        enabled = mesta.isNotEmpty(),
        onClick = {
            scope.launch {
                // Prepared before the dialog opens: the system may kill the app behind it,
                // and after a restart the city list would still be empty when the result arrives.
                val pripraveno = withContext(Dispatchers.IO) {
                    runCatching { CsvExport.vytvorCsv(context, mesta) }
                        .onFailure { Log.w("CsvExport", "Export failed", it) }
                        .isSuccess
                }
                if (pripraveno) {
                    vyberCile.launch(CsvExport.JMENO_SOUBORU)
                } else {
                    Toast.makeText(context, R.string.export_selhal, Toast.LENGTH_SHORT).show()
                }
            }
        }
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_ulozit),
            contentDescription = stringResource(R.string.export_ulozit_popis)
        )
    }
}
