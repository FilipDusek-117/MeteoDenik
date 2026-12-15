package cz.utb.meteodenik

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Root of the Hilt graph. Registered in AndroidManifest.xml as android:name=".MeteoAplikace". */
@HiltAndroidApp
class MeteoAplikace : Application()
