package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the made-up API key to every request (exercise 13.2). Open-Meteo needs no key and ignores this header;
 * the class only shows the way a key travels from local.properties through BuildConfig to the network.
 *
 * The header must NOT be called X-Api-Key: Open-Meteo knows that one, redirects the request to its paid
 * servers and they refuse the made-up key with HTTP 400.
 */
class KlicInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val klic = BuildConfig.METEO_API_KLIC
        if (klic.isEmpty()) return chain.proceed(chain.request())   // a clone without the key still works
        return chain.proceed(chain.request().newBuilder().header(HLAVICKA, klic).build())
    }

    companion object {
        const val HLAVICKA = "X-MeteoDenik-Demo-Klic"
    }
}
