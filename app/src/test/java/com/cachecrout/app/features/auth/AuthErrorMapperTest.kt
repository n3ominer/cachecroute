package com.cachecrout.app.features.auth

import com.cachecrout.app.features.auth.domain.AuthError
import com.cachecrout.app.features.auth.domain.mapFirebaseAuthError
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * S1-09 — À COMPLÉTER : mapping des codes Firebase vers les erreurs métier.
 */
class AuthErrorMapperTest {

    @Test fun email_invalide() {
        assertEquals(AuthError.InvalidEmail, mapFirebaseAuthError("ERROR_INVALID_EMAIL"))
    }

    @Test fun identifiants_incorrects() {
        assertEquals(AuthError.InvalidCredentials, mapFirebaseAuthError("ERROR_INVALID_CREDENTIAL"))
        assertEquals(AuthError.InvalidCredentials, mapFirebaseAuthError("ERROR_WRONG_PASSWORD"))
        assertEquals(AuthError.InvalidCredentials, mapFirebaseAuthError("ERROR_USER_NOT_FOUND"))
    }

    @Test fun email_deja_utilise() {
        assertEquals(AuthError.EmailAlreadyInUse, mapFirebaseAuthError("ERROR_EMAIL_ALREADY_IN_USE"))
    }

    @Test fun mot_de_passe_faible() {
        assertEquals(AuthError.WeakPassword, mapFirebaseAuthError("ERROR_WEAK_PASSWORD"))
    }

    @Test fun reseau_et_trop_de_tentatives() {
        assertEquals(AuthError.Network, mapFirebaseAuthError("ERROR_NETWORK_REQUEST_FAILED"))
        assertEquals(AuthError.TooManyAttempts, mapFirebaseAuthError("ERROR_TOO_MANY_REQUESTS"))
    }

    @Test fun inconnu_par_defaut() {
        assertEquals(AuthError.Unknown, mapFirebaseAuthError(null))
        assertEquals(AuthError.Unknown, mapFirebaseAuthError("ERROR_QUELQUE_CHOSE"))
    }
}
