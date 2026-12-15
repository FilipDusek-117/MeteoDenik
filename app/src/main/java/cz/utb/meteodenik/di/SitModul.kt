package cz.utb.meteodenik.di

import cz.utb.meteodenik.BuildConfig
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.KlicInterceptor
import cz.utb.meteodenik.data.remote.MeteoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

/** The same as the former object Sit, written as recipes for Hilt. */
@Module
@InstallIn(SingletonComponent::class)
object SitModul {

    private const val URL_PREDPOVED = "https://api.open-meteo.com/"
    private const val URL_GEOKODOVANI = "https://geocoding-api.open-meteo.com/"

    @Provides
    @Singleton
    fun poskytniJson(): Json = Json {
        ignoreUnknownKeys = true    // the server sends more fields than the DTO declares
        coerceInputValues = true    // null in a non-null field with a default -> use the default
    }

    /** One client for the whole app: it owns the connection pool, threads and cache. */
    @Provides
    @Singleton
    fun poskytniKlienta(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(KlicInterceptor())
        .apply {
            // BODY logs whole responses and headers -> never in a release build.
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                        redactHeader(KlicInterceptor.HLAVICKA)   // the key must not reach Logcat either
                    }
                )
            }
        }
        .build()

    /** Two instances of the same type Retrofit -> told apart by @Named. */
    @Provides
    @Singleton
    @Named("predpoved")
    fun poskytniRetrofitPredpoved(klient: OkHttpClient, json: Json): Retrofit =
        vyrobRetrofit(URL_PREDPOVED, klient, json)

    @Provides
    @Singleton
    @Named("geokodovani")
    fun poskytniRetrofitGeo(klient: OkHttpClient, json: Json): Retrofit =
        vyrobRetrofit(URL_GEOKODOVANI, klient, json)

    @Provides
    @Singleton
    fun poskytniMeteoApi(@Named("predpoved") retrofit: Retrofit): MeteoApi =
        retrofit.create(MeteoApi::class.java)

    @Provides
    @Singleton
    fun poskytniGeoApi(@Named("geokodovani") retrofit: Retrofit): GeoApi =
        retrofit.create(GeoApi::class.java)

    private fun vyrobRetrofit(zakladniUrl: String, klient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(zakladniUrl)
            .client(klient)   // without this Retrofit builds its own client and ignores timeouts and logging
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))   // lower-case json!
            .build()
}
