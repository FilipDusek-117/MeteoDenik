package cz.utb.meteodenik.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Named

/** Dispatchers are injected, never hardcoded: a test can replace them with a test dispatcher. */
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModul {

    @Provides
    @Named("io")
    fun poskytniIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
