package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.data.remote.dto.GeoMistoDto
import cz.utb.meteodenik.data.remote.dto.PredpovedDto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.NalezeneMesto
import cz.utb.meteodenik.model.StavPocasi
import java.time.LocalDateTime

/** The JSON was readable, but a value in it cannot be a real measurement. */
internal class NeplatnaHodnotaException(zprava: String) : Exception(zprava)

// Wider than the world records (-89.2 and 56.7 °C, 408 km/h), so a real extreme is never refused.
private val ROZSAH_TEPLOTY_C = -100.0..70.0
private val ROZSAH_VLHKOSTI = 0..100
private val ROZSAH_VETRU_KMH = 0.0..500.0

/**
 * HTTPS proves who sent the response, not that it makes sense.
 * Throws NeplatnaHodnotaException, so nonsense never reaches the database.
 */
internal fun PredpovedDto.toDomain(): MeteoZaznam {
    over(current.teplotaC in ROZSAH_TEPLOTY_C, "temperature_2m")
    over(current.vlhkostProcent in ROZSAH_VLHKOSTI, "relative_humidity_2m")
    over(current.rychlostVetruKmH in ROZSAH_VETRU_KMH, "wind_speed_10m")
    return MeteoZaznam(
        cas = LocalDateTime.parse(current.time),   // the only place where the text becomes a date
        teplotaC = current.teplotaC,
        vlhkostProcent = current.vlhkostProcent,
        rychlostVetruKmH = current.rychlostVetruKmH,
        stav = wmoNaStav(current.kodPocasi)
    )
}

private fun over(podminka: Boolean, pole: String) {
    if (!podminka) throw NeplatnaHodnotaException("Value out of range: $pole")
}

internal fun GeoMistoDto.toDomain(): NalezeneMesto = NalezeneMesto(
    nazev = name,
    kraj = admin1,
    stat = country,
    sirka = latitude,
    delka = longitude
)

/** WMO Weather interpretation codes (WW) as used by Open-Meteo. */
private fun wmoNaStav(kod: Int): StavPocasi = when (kod) {
    0 -> StavPocasi.JASNO
    1, 2 -> StavPocasi.POLOJASNO
    3 -> StavPocasi.ZATAZENO
    45, 48 -> StavPocasi.MLHA
    51, 53, 55, 56, 57 -> StavPocasi.MRHOLENI
    61, 63, 65, 66, 67 -> StavPocasi.DEST
    71, 73, 75, 77 -> StavPocasi.SNEZENI
    80, 81, 82, 85, 86 -> StavPocasi.PREHANKY
    95, 96, 99 -> StavPocasi.BOURKA
    else -> StavPocasi.NEZNAMY   // never throw: the code list of a foreign API may grow
}
