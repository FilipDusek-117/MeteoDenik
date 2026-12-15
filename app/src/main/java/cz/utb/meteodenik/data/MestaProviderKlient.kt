package cz.utb.meteodenik.data

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/** One row as a client sees it: built only from the cursor, without any knowledge of Room. */
data class MestoZProvideru(val id: Long, val nazev: String, val teplota: Double?)

/**
 * The client side of MestaProvider. In production the app would read its own data through MeteoRepository;
 * here the longer way through ContentResolver shows what another app would have to do.
 */
@Singleton
class MestaProviderKlient @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {

    /**
     * Main-safe. Within one process the provider runs directly on the calling thread,
     * so a call from the main thread would be refused by Room.
     */
    suspend fun precti(uri: Uri): List<MestoZProvideru> = withContext(ioDispatcher) {
        val kurzor = context.contentResolver.query(uri, PROJEKCE, null, null, null)
            ?: error("Provider not found: $uri")   // null = the system knows no such authority
        kurzor.use { c ->
            buildList {
                while (c.moveToNext()) {   // the cursor starts before the first row
                    add(
                        MestoZProvideru(
                            id = c.getLong(0),
                            nazev = c.getString(1),
                            // getDouble() would turn null into 0.0, a believable but false temperature
                            teplota = if (c.isNull(2)) null else c.getDouble(2)
                        )
                    )
                }
            }
        }
    }

    /** MIME type of the address, null = unknown address. Does not touch the database. */
    fun typ(uri: Uri): String? = context.contentResolver.getType(uri)

    private companion object {
        // The column indexes in precti() follow this order.
        val PROJEKCE = arrayOf(
            MestaKontrakt.SLOUPEC_ID,
            MestaKontrakt.SLOUPEC_NAZEV,
            MestaKontrakt.SLOUPEC_TEPLOTA
        )
    }
}
