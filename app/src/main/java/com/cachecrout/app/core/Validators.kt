package com.cachecrout.app.core

/**
 * Validateurs de formulaire — **Kotlin pur** (aucune dépendance Android), donc faciles à tester.
 *
 * PÉDAGO : on sépare « est-ce valide ? » (ici) de « quel message afficher ? » (dans la couche
 * présentation). Ces fonctions sont la cible des tests `ValidatorsTest`.
 */
object Validators {

    const val MIN_PASSWORD = 8
    const val MAX_PSEUDO = 30

    private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    /** Email : format simple (texte@texte.texte), insensible aux espaces de bord. */
    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    /** Mot de passe : au moins 8 caractères. */
    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD

    /** Confirmation : identique au mot de passe (et non vide). */
    fun passwordsMatch(password: String, confirmation: String): Boolean =
        password.isNotEmpty() && password == confirmation

    /** Pseudo : non vide (hors espaces) et au plus 30 caractères. */
    fun isValidPseudo(pseudo: String): Boolean {
        val trimmed = pseudo.trim()
        return trimmed.isNotEmpty() && trimmed.length <= MAX_PSEUDO
    }
}
