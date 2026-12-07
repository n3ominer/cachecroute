package com.cachecrout.app.features.house.data

import com.cachecrout.app.features.house.domain.House
import com.cachecrout.app.features.house.domain.HouseCodeGenerator
import com.cachecrout.app.features.house.domain.HouseJoinResult
import com.cachecrout.app.features.house.domain.HouseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implémentation EN MÉMOIRE de la section Maison (pas de backend dans le périmètre du cours).
 * Contient la maison de démonstration « Coloc des Lilas » (code 4827) pour que « Rejoindre »
 * soit immédiatement démontrable.
 */
@Singleton
class InMemoryHouseRepository @Inject constructor(
    private val codeGenerator: HouseCodeGenerator,
) : HouseRepository {

    private val houses = mutableMapOf<String, House>()
    private val current = MutableStateFlow<House?>(null)

    init {
        val demo = House(id = "lilas", name = "Coloc des Lilas", code = "4827", memberCount = 4)
        houses[demo.code] = demo
    }

    override fun currentHouse(): Flow<House?> = current.asStateFlow()

    /** Fabrique la maison et la mémorise, SANS la rendre courante (voir `enter`). */
    override suspend fun createHouse(name: String): House {
        val code = codeGenerator.generate(houses.keys)
        val house = House(id = code, name = name.trim(), code = code, memberCount = 1)
        houses[code] = house
        return house
    }

    override suspend fun joinHouse(code: String): HouseJoinResult {
        val house = houses[code] ?: return HouseJoinResult.NotFound
        current.value = house
        return HouseJoinResult.Success(house)
    }

    override fun enter(code: String) {
        current.value = houses[code] ?: return
    }
}
