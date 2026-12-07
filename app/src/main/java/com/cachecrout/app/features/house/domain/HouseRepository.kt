package com.cachecrout.app.features.house.domain

import kotlinx.coroutines.flow.Flow

/**
 * Contrat de la section Maison. Implémentation par défaut : `InMemoryHouseRepository`
 * (avec la maison de démo « Coloc des Lilas » / code 4827).
 *
 * PÉDAGO : `currentHouse()` est l'état réactif lu par `RootViewModel` (`null` = pas de maison →
 * écran de choix). Noter la nuance entre les deux chemins d'entrée :
 *  - `createHouse` FABRIQUE la maison mais ne l'active PAS : l'utilisateur doit d'abord voir
 *    l'écran de succès avec son code. C'est `enter(code)` qui la rend courante. Sans ce découpage,
 *    la maison deviendrait courante immédiatement et l'écran de succès serait court-circuité.
 *  - `joinHouse` active directement : il n'y a pas d'écran intermédiaire.
 */
interface HouseRepository {
    /** Maison courante, réactive : `null` = aucune maison choisie. */
    fun currentHouse(): Flow<House?>

    /** Crée une maison et génère son code. Ne la rend PAS courante (voir `enter`). */
    suspend fun createHouse(name: String): House

    /** Rejoint une maison par son code à 4 chiffres, et la rend courante en cas de succès. */
    suspend fun joinHouse(code: String): HouseJoinResult

    /**
     * Rend courante une maison déjà connue (celle qu'on vient de créer).
     *
     * PÉDAGO : transposition du `enter(_ house:)` iOS. Ici on passe le CODE et non l'objet, parce
     * que l'écran de succès ne reçoit que des arguments de route : le repository, lui, connaît déjà
     * la maison correspondante.
     */
    fun enter(code: String)
}
