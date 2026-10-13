package com.cachecrout.app.di

import com.cachecrout.app.BuildConfig
import com.cachecrout.app.features.auth.data.FakeAuthRepository
import com.cachecrout.app.features.auth.data.FirebaseAuthRepository
import com.cachecrout.app.features.auth.domain.AuthRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

/**
 * Câblage Hilt de l'authentification.
 *
 * PÉDAGO : le choix de l'implémentation se fait ICI, à un seul endroit, selon des drapeaux de build
 *  (`-PuseFakeAuth`, `-PuseAuthEmulator`, voir `app/build.gradle.kts`). Les écrans et le ViewModel
 *  ne dépendent que de l'interface `AuthRepository` : ils ne savent pas si c'est Firebase ou le fake.
 *  On utilise `Provider<T>` pour ne construire `FirebaseAuth` QUE si on en a besoin (en mode fake,
 *  Firebase n'est jamais touché).
 */
@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        val auth = Firebase.auth
        if (BuildConfig.USE_AUTH_EMULATOR) {
            val (host, port) = BuildConfig.AUTH_EMULATOR_HOST.split(":")
            auth.useEmulator(host, port.toInt())
        }
        return auth
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        firebase: Provider<FirebaseAuthRepository>,
        fake: Provider<FakeAuthRepository>,
    ): AuthRepository = if (BuildConfig.USE_FAKE_AUTH) fake.get() else firebase.get()
}
