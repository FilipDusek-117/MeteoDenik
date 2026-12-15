package cz.utb.meteodenik

import android.app.Application
import android.os.StrictMode
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Root of the Hilt graph. Registered in AndroidManifest.xml as android:name=".MeteoAplikace".
 * Configuration.Provider: WorkManager takes its configuration from here on the first getInstance().
 */
@HiltAndroidApp
class MeteoAplikace : Application(), Configuration.Provider {

    /** Knows every @HiltWorker; for a plain worker it returns null and WorkManager falls back to reflection. */
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()   // Hilt injects the fields here
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    // setThreadPolicy() replaces the default policy: without this line, network access
                    // on the main thread would only be logged in debug and crash first in release.
                    .penaltyDeathOnNetwork()
                    .build()
            )
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
