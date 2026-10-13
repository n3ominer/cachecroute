package com.cachecrout.app.navigation

/**
 * Écran de départ calculé au lancement (voir `RootViewModel`).
 *
 * PÉDAGO : un `sealed interface` = un ensemble FERMÉ d'états. Le `when` sur ces états est
 * exhaustif (le compilateur vérifie qu'on n'en oublie aucun). Les séances suivantes ajouteront
 * `Auth` (connexion) et `House` (choix de maison).
 */
sealed interface StartDestination {
    /** On lit encore l'état (session, onboarding) : on garde le splash. */
    data object Loading : StartDestination

    /** Onboarding pas encore vu. */
    data object Onboarding : StartDestination

    /** Onboarding vu mais utilisateur non connecté. */
    data object Auth : StartDestination

    /** Connecté mais sans maison : choix créer / rejoindre. */
    data object House : StartDestination

    /** Accueil (placeholder tant que les onglets n'existent pas). */
    data object Home : StartDestination
}
