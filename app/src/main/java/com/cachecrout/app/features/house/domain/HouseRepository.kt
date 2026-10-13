package com.cachecrout.app.features.house.domain

import kotlinx.coroutines.flow.Flow

/**
 * Contrat de la section Maison. Implémentation par défaut : `InMemoryHouseRepository`
 * (avec la maison de démo « Coloc des Lilas » / code 4827).
 */
interface HouseRepository {
    /** Maison courante, réactive : `null` = aucune maison choisie. */
    fun currentHouse(): Flow<House?>

    /** Crée une maison, génère son code, et la définit comme courante. */
    suspend fun createHouse(name: String): House

    /** Rejoint une maison par son code à 4 chiffres. */
    suspend fun joinHouse(code: String): HouseJoinResult
}
