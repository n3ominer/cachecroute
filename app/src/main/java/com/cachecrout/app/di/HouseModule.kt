package com.cachecrout.app.di

import com.cachecrout.app.features.house.data.InMemoryHouseRepository
import com.cachecrout.app.features.house.domain.HouseRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Câblage Hilt de la section Maison : l'interface `HouseRepository` est fournie par
 * `InMemoryHouseRepository`, et on fournit la source d'aléa pour le générateur de code.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class HouseModule {

    @Binds
    @Singleton
    abstract fun bindHouseRepository(impl: InMemoryHouseRepository): HouseRepository

    companion object {
        @Provides
        fun provideRandom(): Random = Random.Default
    }
}
