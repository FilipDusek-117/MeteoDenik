package cz.utb.meteodenik.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Exact shape of the Open-Meteo /v1/forecast response. Fields we do not need
// (generationtime_ms, utc_offset_seconds, ...) are skipped thanks to ignoreUnknownKeys.
@Serializable
data class PredpovedDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val elevation: Double,
    @SerialName("current_units") val jednotky: JednotkyDto,
    val current: AktualneDto
)

@Serializable
data class JednotkyDto(
    @SerialName("temperature_2m") val teplota: String,
    @SerialName("wind_speed_10m") val vitr: String
)

@Serializable
data class AktualneDto(
    val time: String,   // kept as text; parsing belongs to the mapper
    val interval: Int,
    @SerialName("temperature_2m") val teplotaC: Double,
    @SerialName("relative_humidity_2m") val vlhkostProcent: Int,
    @SerialName("weather_code") val kodPocasi: Int,   // WMO code, turned into StavPocasi by the mapper
    @SerialName("wind_speed_10m") val rychlostVetruKmH: Double
)
