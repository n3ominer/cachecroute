package com.cachecrout.app.features.auth.domain

/**
 * Traduit un code d'erreur Firebase (`FirebaseAuthException.errorCode`) en `AuthError` métier.
 *
 * PÉDAGO : fonction **pure** (entrée = `String?`, sortie = `AuthError`), donc testable sans
 * Firebase ni Android. C'est la cible de `AuthErrorMapperTest`.
 */
fun mapFirebaseAuthError(errorCode: String?): AuthError = when (errorCode) {
    "ERROR_INVALID_EMAIL" -> AuthError.InvalidEmail
    "ERROR_INVALID_CREDENTIAL",
    "ERROR_WRONG_PASSWORD",
    "ERROR_USER_NOT_FOUND",
    "ERROR_USER_DISABLED" -> AuthError.InvalidCredentials
    "ERROR_EMAIL_ALREADY_IN_USE" -> AuthError.EmailAlreadyInUse
    "ERROR_WEAK_PASSWORD" -> AuthError.WeakPassword
    "ERROR_NETWORK_REQUEST_FAILED" -> AuthError.Network
    "ERROR_TOO_MANY_REQUESTS" -> AuthError.TooManyAttempts
    else -> AuthError.Unknown
}
