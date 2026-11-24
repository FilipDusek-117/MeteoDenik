package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.NalezeneMesto

/** Single entry point for weather data. Returns domain models only. */
interface MeteoRepository {

    /** Current weather for the given city; [vynutitObnovu] bypasses the in-memory cache. */
    suspend fun aktualniPocasi(mesto: Mesto, vynutitObnovu: Boolean = false): VysledekSite<MeteoZaznam>

    /** City search by name (geocoding). */
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
