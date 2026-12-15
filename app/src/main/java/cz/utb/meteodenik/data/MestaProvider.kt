package cz.utb.meteodenik.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.model.jePlatneMesto
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Cities from Room for other apps (exercise 10.2):
 *  - content://cz.utb.meteodenik.provider/mesta      all cities
 *  - content://cz.utb.meteodenik.provider/mesta/<id> one city
 *
 * Calls from other processes come on several Binder threads at once, so the class holds no mutable state.
 */
class MestaProvider : ContentProvider() {

    /** Hilt cannot inject into a ContentProvider; an entry point is the way to ask the graph directly. */
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface MestaProviderVstup {
        fun mestoDao(): MestoDao
    }

    // Lazy, NOT in onCreate(): the system creates providers before Application.onCreate(), on the main thread
    // and on every start of the process. The Hilt graph does not have to be ready there, and opening
    // the database would slow down every start even if nobody ever asks this provider.
    private val dao: MestoDao by lazy {
        val aplikace = requireNotNull(context).applicationContext
        EntryPointAccessors.fromApplication(aplikace, MestaProviderVstup::class.java).mestoDao()
    }

    private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(MestaKontrakt.AUTHORITY, MestaKontrakt.CESTA_MESTA, KOD_SEZNAM)
        addURI(MestaKontrakt.AUTHORITY, "${MestaKontrakt.CESTA_MESTA}/#", KOD_JEDEN)   // # = digits only
    }

    override fun onCreate(): Boolean = true

    override fun getType(uri: Uri): String? = when (matcher.match(uri)) {
        KOD_SEZNAM -> MestaKontrakt.TYP_SEZNAM
        KOD_JEDEN -> MestaKontrakt.TYP_JEDEN
        else -> null
    }

    /**
     * Rows are always ordered by name. [selection], [selectionArgs] and [sortOrder] are not supported
     * and are ignored: text from a client never gets into SQL.
     */
    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val mesta = when (val kod = matcher.match(uri)) {
            KOD_SEZNAM -> dao.mestaProProvider()
            KOD_JEDEN -> {
                val id = ContentUris.parseId(uri)
                dao.mestaProProvider().filter { it.id.toLong() == id }
            }
            // An exception, not an empty cursor: "no rows" would be a lie about an address that does not exist.
            else -> throw IllegalArgumentException("Neznámé URI: $uri (kód $kod)")
        }

        // Exactly the columns the client asked for, in the same order.
        val sloupce = projection ?: VYCHOZI_SLOUPCE
        val kurzor = MatrixCursor(sloupce, mesta.size)
        mesta.forEach { mesto ->
            val radek = kurzor.newRow()
            sloupce.forEach { sloupec ->
                radek.add(
                    when (sloupec) {
                        MestaKontrakt.SLOUPEC_ID -> mesto.id.toLong()
                        MestaKontrakt.SLOUPEC_NAZEV -> mesto.nazev
                        MestaKontrakt.SLOUPEC_SIRKA -> mesto.sirka
                        MestaKontrakt.SLOUPEC_DELKA -> mesto.delka
                        MestaKontrakt.SLOUPEC_TEPLOTA -> mesto.teplota
                        else -> throw IllegalArgumentException("Unknown column: $sloupec")
                    }
                )
            }
        }
        // The other half of notifyChange(): the cursor listens for changes of its address.
        kurzor.setNotificationUri(requireNotNull(context).contentResolver, uri)
        return kurzor
    }

    /** Only into the list address. Returns null when a city of the same name already exists. */
    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        require(matcher.match(uri) == KOD_SEZNAM) { "Insert is supported only on ${MestaKontrakt.URI_MESTA}, not on $uri" }
        val mesto = MestoEntity(
            nazev = povinny(MestaKontrakt.SLOUPEC_NAZEV, values?.getAsString(MestaKontrakt.SLOUPEC_NAZEV)),
            sirka = povinny(MestaKontrakt.SLOUPEC_SIRKA, values?.getAsDouble(MestaKontrakt.SLOUPEC_SIRKA)),
            delka = povinny(MestaKontrakt.SLOUPEC_DELKA, values?.getAsDouble(MestaKontrakt.SLOUPEC_DELKA))
        )
        require(jePlatneMesto(mesto.nazev, mesto.sirka, mesto.delka)) { "City name or coordinates out of range" }
        val noveId = dao.vlozMestoBlokujici(mesto)
        if (noveId == -1L) return null
        oznamZmenu()
        return ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, noveId)
    }

    /** Only one city at a time: a mistaken delete on the list address must not wipe the whole table. */
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        require(matcher.match(uri) == KOD_JEDEN) { "Delete is supported only on ${MestaKontrakt.URI_MESTA}/<id>, not on $uri" }
        val smazano = dao.smazMestoBlokujici(ContentUris.parseId(uri))
        if (smazano > 0) oznamZmenu()
        return smazano
    }

    // Not supported on purpose: a city is only a name with its coordinates, so a "changed" city is a different city
    // (delete + insert), and temperatures come only from the network. The exception says so honestly,
    // returning 0 would look like "no such row".
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException("MestaProvider does not support update")

    private fun <T : Any> povinny(sloupec: String, hodnota: T?): T =
        requireNotNull(hodnota) { "Missing or invalid column: $sloupec" }

    /** Notifies the observers of the list and of all its rows. */
    private fun oznamZmenu() {
        requireNotNull(context).contentResolver.notifyChange(MestaKontrakt.URI_MESTA, null)
    }

    private companion object {
        const val KOD_SEZNAM = 1
        const val KOD_JEDEN = 2

        /** Used when the client passes no projection. */
        val VYCHOZI_SLOUPCE = arrayOf(
            MestaKontrakt.SLOUPEC_ID,
            MestaKontrakt.SLOUPEC_NAZEV,
            MestaKontrakt.SLOUPEC_SIRKA,
            MestaKontrakt.SLOUPEC_DELKA,
            MestaKontrakt.SLOUPEC_TEPLOTA
        )
    }
}
