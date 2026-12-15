package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Refreshes the weather even when the app is closed. Context and parameters come from WorkManager,
 * the repository from Hilt. Nothing is returned to the UI: the list gets new rows through the Room Flow.
 */
@HiltWorker
class AktualizaceWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted parametry: WorkerParameters,
    private val repository: MeteoRepository
) : CoroutineWorker(appContext, parametry) {

    override suspend fun doWork(): Result {
        // The same method as MestaViewModel.obnov(): network -> Room.
        val duvod = repository.obnovPocasi()
        return when {
            duvod == null -> {
                Log.i(TAG, "Weather refreshed (attempt ${runAttemptCount + 1})")
                Result.success(workDataOf(KLIC_OBNOVENO_V to System.currentTimeMillis()))
            }
            duvod in NEMA_SMYSL_OPAKOVAT -> Result.failure(workDataOf(KLIC_DUVOD to duvod.name))
            runAttemptCount < MAX_OPAKOVANI -> Result.retry()
            else -> Result.failure(workDataOf(KLIC_DUVOD to duvod.name))
        }
    }

    companion object {
        private const val TAG = "AktualizaceWorker"
        private const val MAX_OPAKOVANI = 3
        const val KLIC_OBNOVENO_V = "obnovenoV"
        const val KLIC_DUVOD = "duvod"

        /** 4xx and an unreadable response are mistakes on our side, retrying does not help. */
        private val NEMA_SMYSL_OPAKOVAT =
            setOf(DuvodSelhani.CHYBA_POZADAVKU, DuvodSelhani.NEPLATNA_ODPOVED)
    }
}
