package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/** Periodic download of the weekly history. Input: city name, output: number of downloaded days. */
@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted parametry: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(appContext, parametry) {

    override suspend fun doWork(): Result {
        // A missing input is a bug in the request, retrying would not fix it.
        val mesto = inputData.getString(KLIC_MESTO) ?: return Result.failure()
        return try {
            val hodnoty = zdroj.tydenniHistorie(mesto)
            Log.i(TAG, "$mesto: ${hodnoty.size} days downloaded (attempt ${runAttemptCount + 1})")
            Result.success(workDataOf(KLIC_POCET_DNU to hodnoty.size))
        } catch (e: CancellationException) {
            throw e   // the system stopped the work (e.g. a constraint is no longer met), not a failure
        } catch (e: Exception) {
            Log.w(TAG, "$mesto: attempt ${runAttemptCount + 1} failed: ${e.message}")
            // Attempts 0, 1 and 2 are retried with backoff, the fourth one gives up.
            if (runAttemptCount < MAX_OPAKOVANI) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val TAG = "HistorieWorker"
        private const val MAX_OPAKOVANI = 3
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET_DNU = "pocetDnu"
    }
}
