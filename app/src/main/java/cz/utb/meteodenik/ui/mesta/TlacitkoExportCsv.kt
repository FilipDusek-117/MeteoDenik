package cz.utb.meteodenik.ui.mesta

import android.content.Intent
import android.util.Log
import android.widget.Toast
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

// Starting another app needs an activity Context, which must not be kept in a ViewModel, so it is done here.
@Composable
fun TlacitkoExportCsv(mesta: List<MestoSPocasim>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val titulekNabidky = stringResource(R.string.export_chooser)

    IconButton(
        enabled = mesta.isNotEmpty(),
        onClick = {
            scope.launch {
                // The file must be complete before the intent leaves, otherwise the receiver gets an empty attachment.
                val uri = withContext(Dispatchers.IO) {
                    runCatching { CsvExport.vytvorCsv(context, mesta) }
                        .onFailure { Log.w("CsvExport", "Export failed", it) }
                        .getOrNull()
                }
                if (uri == null) {
                    Toast.makeText(context, R.string.export_selhal, Toast.LENGTH_SHORT).show()
                } else {
                    context.startActivity(Intent.createChooser(CsvExport.sdilejIntent(uri), titulekNabidky))
                }
            }
        }
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_sdilet),
            contentDescription = stringResource(R.string.export_csv_popis)
        )
    }
}
