package com.cachecrout.app.features.house.domain

/** Une maison (foyer partagé). `code` = code d'invitation à 4 chiffres. */
data class House(
    val id: String,
    val name: String,
    val code: String,
    val memberCount: Int = 1,
)

/** Résultat d'une tentative de « rejoindre ». */
sealed interface HouseJoinResult {
    data class Success(val house: House) : HouseJoinResult
    data object NotFound : HouseJoinResult
}
