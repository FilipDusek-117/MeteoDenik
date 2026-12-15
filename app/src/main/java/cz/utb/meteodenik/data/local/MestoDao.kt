package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Queries only; KSP generates MestoDao_Impl at build time. Reading = Flow, writing = suspend.
 * The exception are the blocking methods at the end, which are only for MestaProvider.
 */
@Dao
interface MestoDao {

    /** Live view: Room emits a new list after every change of the mesta or zaznamy table. */
    @Transaction   // two queries (cities, then their measurements) must see the same data
    @Query("SELECT * FROM mesta ORDER BY id")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    /** One-off read for the refresh in the repository. */
    @Query("SELECT * FROM mesta ORDER BY id")
    suspend fun nactiMesta(): List<MestoEntity>

    /** IGNORE: a duplicate name (unique index) silently does nothing and returns -1. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    /** Returns the number of deleted rows; the city's measurements go with it (CASCADE). */
    @Query("DELETE FROM mesta WHERE id = :id")
    suspend fun smazMesto(id: Int): Int

    /** REPLACE: the same city and measurement time overwrites the existing row. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun ulozZaznam(zaznam: ZaznamEntity): Long

    // --- Blocking methods, only for MestaProvider -------------------------------------------------
    // Not suspend: ContentProvider is a synchronous interface. query(), insert() and delete() must return
    // the finished result to the caller, so there is no coroutine to suspend. Calls from other apps come
    // on Binder threads, our own client calls on Dispatchers.IO; Room refuses the main thread by itself.

    /** Cities with their latest temperature; NULL for a city without a measurement. */
    @Query(
        """
        SELECT m.id AS id, m.nazev AS nazev, m.zem_sirka AS sirka, m.zem_delka AS delka,
               (SELECT z.teplota_c FROM zaznamy z
                 WHERE z.mesto_id = m.id
                 ORDER BY z.zmereno_v DESC LIMIT 1) AS teplota
        FROM mesta m
        ORDER BY m.nazev
        """
    )
    fun mestaProProvider(): List<MestoProProvider>

    /** Returns the new id, or -1 when a city of the same name already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun vlozMestoBlokujici(mesto: MestoEntity): Long

    /** Returns the number of deleted rows. Long: narrowing an id from a URI to Int could hit another city. */
    @Query("DELETE FROM mesta WHERE id = :id")
    fun smazMestoBlokujici(id: Long): Int
}
