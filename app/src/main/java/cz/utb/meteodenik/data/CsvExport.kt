package cz.utb.meteodenik.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cz.utb.meteodenik.model.MestoSPocasim
import java.io.File
import java.io.IOException

/** Export of the city list to CSV and its sharing through FileProvider (exercise 10.1). */
object CsvExport {
    const val JMENO_SOUBORU = "meteodenik.csv"
    private const val PODSLOZKA = "export"   // must match res/xml/file_paths.xml
    private const val ODDELOVAC = ';'        // Czech Excel expects a semicolon: the comma is its decimal separator

    /** Writes files/export/meteodenik.csv and returns its content:// address. Blocking: call it on Dispatchers.IO. */
    fun vytvorCsv(context: Context, mesta: List<MestoSPocasim>): Uri {
        val soubor = exportniSoubor(context).apply { parentFile?.mkdirs() }
        // use {} closes the writer; without it the text could stay in the buffer and the file would have 0 bytes.
        soubor.bufferedWriter(Charsets.UTF_8).use { out ->
            out.write("\uFEFF")   // BOM: without it Excel does not recognize UTF-8 and breaks the diacritics
            out.write("id${ODDELOVAC}mesto${ODDELOVAC}teplota\n")
            mesta.forEach { (mesto, pocasi) ->
                // A city without a measurement gets an empty cell, not a zero.
                val teplota = pocasi?.teplotaC?.toString()?.replace('.', ',').orEmpty()
                out.write("${mesto.id}$ODDELOVAC${escapuj(mesto.nazev)}$ODDELOVAC$teplota\n")
            }
        }
        // Throws IllegalArgumentException when the file lies outside the folders from file_paths.xml.
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)
    }

    /**
     * Copies the file made by [vytvorCsv] to a document the user picked in the system dialog.
     * Blocking: call it on Dispatchers.IO.
     */
    fun zkopirujDo(context: Context, cil: Uri) {
        // "wt" truncates an existing file; plain "w" could leave the end of the older, longer content there.
        val vystup = context.contentResolver.openOutputStream(cil, "wt")
            ?: throw IOException("Cannot open $cil for writing")
        vystup.use { out -> exportniSoubor(context).inputStream().use { it.copyTo(out) } }
    }

    fun sdilejIntent(uri: Uri): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        // Temporary right to read this one address, given only to the app the user picks.
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    private fun exportniSoubor(context: Context): File = File(File(context.filesDir, PODSLOZKA), JMENO_SOUBORU)

    /** Quoted value: separators inside are harmless, an inner quote is doubled. */
    private fun escapuj(hodnota: String): String = "\"" + hodnota.replace("\"", "\"\"") + "\""
}
