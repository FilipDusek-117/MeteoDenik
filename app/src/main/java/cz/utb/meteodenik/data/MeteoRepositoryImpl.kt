package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.doDomeny
import cz.utb.meteodenik.data.local.naEntitu
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import cz.utb.meteodenik.model.jePlatneMesto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// The only class that knows both the DAO and the APIs. The in-memory cache from lesson 11 is gone:
// the database replaced it and, unlike the cache, survives the process.
@Singleton
class MeteoRepositoryImpl @Inject constructor(
    private val dao: MestoDao,
    private val meteoApi: MeteoApi,
    private val geoApi: GeoApi
) : MeteoRepository {

    override fun sledujMesta(): Flow<List<MestoSPocasim>> =
        dao.sledujMestaSMerenimi().map { radky -> radky.map { it.doDomeny() } }

    override suspend fun obnovPocasi(): DuvodSelhani? {
        var prvniChyba: DuvodSelhani? = null
        for (mesto in dao.nactiMesta()) {
            // Mapping stays inside bezpecneVolani, so a malformed date is a NEPLATNA_ODPOVED, not a crash.
            val vysledek = bezpecneVolani {
                meteoApi.aktualniPocasi(sirka = mesto.sirka, delka = mesto.delka).toDomain()
            }
            when (vysledek) {
                // The only write into the source of truth. The UI learns about it through the Flow.
                is VysledekSite.Uspech -> dao.ulozZaznam(vysledek.data.naEntitu(mesto.id))
                // Nothing is written on failure: the last good data stay in the database.
                is VysledekSite.Selhani -> if (prvniChyba == null) prvniChyba = vysledek.duvod
            }
        }
        return prvniChyba
    }

    override suspend fun pridejMesto(nalezene: NalezeneMesto) {
        // No network call: the new city gets its weather on the next refresh.
        dao.vlozMesto(MestoEntity(nazev = nalezene.nazev, sirka = nalezene.sirka, delka = nalezene.delka))
    }

    override suspend fun smazMesto(mesto: Mesto) {
        dao.smazMesto(mesto.id)
    }

    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani {
            geoApi.najdiMesta(nazev = dotaz).results
                .map { it.toDomain() }
                // One broken suggestion is left out, the others stay usable.
                .filter { jePlatneMesto(it.nazev, it.sirka, it.delka) }
        }
}
