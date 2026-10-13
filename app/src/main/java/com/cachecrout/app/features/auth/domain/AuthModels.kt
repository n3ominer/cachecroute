package com.cachecrout.app.features.auth.domain

/** Utilisateur authentifié (vue métier, indépendante de Firebase). */
data class AuthUser(
    val uid: String,
    val pseudo: String?,
    val email: String?,
)

/**
 * Erreurs d'authentification « métier » (indépendantes de Firebase).
 *
 * PÉDAGO : on ne laisse JAMAIS remonter un code technique à l'écran. On le traduit d'abord en une
 * de ces valeurs, puis la couche présentation choisit le message (FR/EN) et où l'afficher
 * (sous un champ ou dans la carte d'erreur globale).
 */
enum class AuthError {
    InvalidEmail,
    InvalidCredentials,
    EmailAlreadyInUse,
    WeakPassword,
    Network,
    TooManyAttempts,
    Unknown,
}

/** Résultat d'une opération d'authentification. */
sealed interface AuthResult {
    data class Success(val user: AuthUser) : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}
