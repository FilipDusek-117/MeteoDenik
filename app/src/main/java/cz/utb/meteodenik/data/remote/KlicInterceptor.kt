package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the made-up API key to every request (exercise 13.2). Open-Meteo needs no key and ignores the header;
 * the class only shows the way a key travels from local.properties through BuildConfig to the network.
 */
class KlicInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val klic = BuildConfig.METEO_API_KLIC
        if (klic.isEmpty()) return chain.proceed(chain.request())   // a clone without the key still works
        return chain.proceed(chain.request().newBuilder().header(HLAVICKA, klic).build())
    }

    companion object {
        const val HLAVICKA = "X-Api-Key"
    }
}
