package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Temporary place where the network layer is assembled. Lesson 12 replaces it
 * with a Hilt module — the same rule as for MestaZdroj from lesson 08.
 */
object Sit {

    private const val URL_PREDPOVED = "https://api.open-meteo.com/"
    private const val URL_GEOKODOVANI = "https://geocoding-api.open-meteo.com/"

    private val json = Json {
        ignoreUnknownKeys = true    // the server sends more fields than the DTO declares
        coerceInputValues = true    // null in a non-null field with a default -> use the default
    }

    // One client for the whole app: it owns the connection pool, threads and cache.
    private val klient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .apply {
            // BODY logs whole responses and headers -> never in a release build.
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    }
                )
            }
        }
        .build()

    private fun retrofit(zakladniUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(zakladniUrl)
        .client(klient)   // without this Retrofit builds its own client and ignores timeouts and logging
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))   // lower-case json!
        .build()

    val meteoApi: MeteoApi by lazy { retrofit(URL_PREDPOVED).create(MeteoApi::class.java) }
    val geoApi: GeoApi by lazy { retrofit(URL_GEOKODOVANI).create(GeoApi::class.java) }
}
