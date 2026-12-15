package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first: the database is the single source of truth.
 * Reading never touches the network; the refresh only writes to the database and returns no data.
 */
interface MeteoRepository {

    /** READING: live view into the database. Never calls the network. */
    fun sledujMesta(): Flow<List<MestoSPocasim>>

    /** REFRESH: network -> database. null = success, otherwise the reason of the first failure. */
    suspend fun obnovPocasi(): DuvodSelhani?

    suspend fun pridejMesto(nalezene: NalezeneMesto)

    suspend fun smazMesto(mesto: Mesto)

    /** City search by name (geocoding). Search results are not stored, so they come straight back. */
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
