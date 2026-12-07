package com.cachecrout.app.features.house

import com.cachecrout.app.features.house.domain.House
import com.cachecrout.app.features.house.domain.HouseJoinResult
import com.cachecrout.app.features.house.domain.HouseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Faux repository Maison écrit à la main, à état contrôlable. Sert aux tests de `RootViewModel`
 * et de `JoinHouseViewModel` (indépendamment de l'implémentation en mémoire).
 */
class FakeHouseRepository(
    initial: House? = null,
    private val validCode: String = "4827",
) : HouseRepository {

    private val state = MutableStateFlow(initial)

    override fun currentHouse(): Flow<House?> = state.asStateFlow()

    /** Comme l'implémentation réelle : créer ne rend pas la maison courante. */
    override suspend fun createHouse(name: String): House =
        House(id = "fake", name = name, code = "0000")

    override suspend fun joinHouse(code: String): HouseJoinResult =
        if (code == validCode) {
            val house = House(id = "fake", name = "Maison test", code = code)
            state.value = house
            HouseJoinResult.Success(house)
        } else {
            HouseJoinResult.NotFound
        }

    override fun enter(code: String) {
        state.value = House(id = "fake", name = "Maison test", code = code)
    }
}
