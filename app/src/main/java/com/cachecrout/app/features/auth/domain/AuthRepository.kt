package com.cachecrout.app.features.auth.domain

import kotlinx.coroutines.flow.Flow

/**
 * Contrat d'authentification. Deux implémentations : `FirebaseAuthRepository` (réel / émulateur)
 * et `FakeAuthRepository` (hors réseau, tests). Le reste de l'app ne dépend que de cette interface.
 */
interface AuthRepository {

    /** Session courante, réactive : `null` = déconnecté. Utilisé par `RootViewModel`. */
    val authState: Flow<AuthUser?>

    /** Session courante (instantané). */
    val currentUser: AuthUser?

    /** Inscription : crée le compte et renseigne le pseudo (displayName). */
    suspend fun signUp(pseudo: String, email: String, password: String): AuthResult

    /** Connexion email / mot de passe. */
    suspend fun signIn(email: String, password: String): AuthResult

    /** Déconnexion. */
    fun signOut()
}
