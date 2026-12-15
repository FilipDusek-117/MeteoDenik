package cz.utb.meteodenik.data

import android.net.Uri
import cz.utb.meteodenik.BuildConfig

/** Public contract of MestaProvider: everything a client needs to know (exercise 10.2). */
object MestaKontrakt {
    // cz.utb.meteodenik.provider. Built from applicationId the same way as in the manifest, so they cannot differ.
    const val AUTHORITY = BuildConfig.APPLICATION_ID + ".provider"
    const val CESTA_MESTA = "mesta"
    val URI_MESTA: Uri = Uri.parse("content://$AUTHORITY/$CESTA_MESTA")

    const val SLOUPEC_ID = "_id"            // Android convention for the primary key
    const val SLOUPEC_NAZEV = "nazev"
    const val SLOUPEC_SIRKA = "sirka"
    const val SLOUPEC_DELKA = "delka"
    const val SLOUPEC_TEPLOTA = "teplota"   // read-only: latest measurement in °C, null = not measured yet

    // dir = any number of rows, item = exactly one row
    const val TYP_SEZNAM = "vnd.android.cursor.dir/vnd.cz.utb.meteodenik.mesto"
    const val TYP_JEDEN = "vnd.android.cursor.item/vnd.cz.utb.meteodenik.mesto"
}
