package cz.utb.meteodenik.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MeteoDatabaze
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModul {

    /** @Singleton: two instances would write to the same file, but neither Flow would see the other's writes. */
    @Provides
    @Singleton
    fun poskytniDatabazi(@ApplicationContext context: Context): MeteoDatabaze {
        Log.d("Databaze", "poskytniDatabazi: creating meteo.db")   // must appear exactly once per process
        return Room.databaseBuilder(context, MeteoDatabaze::class.java, "meteo.db")
            // DEVELOPMENT ONLY: without a migration to a new version the database is wiped and recreated.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    /** DAO is not @Singleton — it is just a handle into the database, which is. */
    @Provides
    fun poskytniMestoDao(databaze: MeteoDatabaze): MestoDao = databaze.mestoDao()
}
