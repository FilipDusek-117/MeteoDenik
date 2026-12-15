package cz.utb.meteodenik.di

import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.MeteoRepositoryImpl
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.data.nastaveni.NastaveniUloziste
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** "Whoever asks for interface X gets implementation Y" — the one place where that is decided. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModul {   // abstract class, because @Binds has no body

    @Binds
    @Singleton
    abstract fun vazMeteoRepository(impl: MeteoRepositoryImpl): MeteoRepository

    @Binds
    @Singleton
    abstract fun vazNastaveni(impl: NastaveniUloziste): Nastaveni
}
