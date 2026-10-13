package com.cachecrout.app.di

import com.cachecrout.app.features.onboarding.data.OnboardingRepositoryImpl
import com.cachecrout.app.features.onboarding.domain.OnboardingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * PÉDAGO : `@Binds` dit à Hilt « quand on demande l'interface OnboardingRepository, fournis
 * l'implémentation OnboardingRepositoryImpl ». Plus léger que `@Provides` quand l'implémentation
 * a déjà un constructeur `@Inject`.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class OnboardingModule {

    @Binds
    @Singleton
    abstract fun bindOnboardingRepository(impl: OnboardingRepositoryImpl): OnboardingRepository
}
