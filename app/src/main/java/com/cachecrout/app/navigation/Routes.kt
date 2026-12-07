package com.cachecrout.app.navigation

import kotlinx.serialization.Serializable

/*
 * PÉDAGO : routes TYPÉES (Navigation Compose + kotlinx.serialization).
 * Chaque destination est un type sérialisable : on navigue avec `navController.navigate(Home)`
 * au lieu de chaînes « home/{arg} ». Le compilateur vérifie les arguments.
 *
 * Le socle ne connaît qu'une destination (l'accueil). Les séances ajoutent ici leurs routes
 * (Onboarding, Auth, Maison…).
 */

@Serializable
object Onboarding

@Serializable
object Login

@Serializable
object Signup

@Serializable
object Home
