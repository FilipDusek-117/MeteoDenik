package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

/** Simulated source of the weekly temperature history (exercise 9.1). */
class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {

    /**
     * Main-safe: may be called from any thread, the switch happens here, next to the blocking call.
     * Throws IllegalStateException in about one call out of four.
     */
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d(TAG, "withContext start ($nazevMesta): ${Thread.currentThread().name}")
        // Intentional: stands for a blocking third-party library that cannot be rewritten to suspend.
        Thread.sleep(2000)
        Log.d(TAG, "withContext end ($nazevMesta): ${Thread.currentThread().name}")

        // sleep() ignores cancellation. Without this check the error below would win over
        // CancellationException and the cancelled caller would handle it as a real failure.
        ensureActive()

        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        List(7) { Random.nextDouble(-5.0, 28.0) }
    }

    companion object {
        private const val TAG = "Historie"

        /** The history has no city picker yet, so the screen and the scheduled work share this city. */
        const val VYCHOZI_MESTO = "Zlín"
    }
}
