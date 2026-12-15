package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Queries only; KSP generates MestoDao_Impl at build time. Reading = Flow, writing = suspend. */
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
}
