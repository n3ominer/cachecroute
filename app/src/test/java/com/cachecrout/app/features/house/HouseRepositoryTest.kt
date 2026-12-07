package com.cachecrout.app.features.house

import com.cachecrout.app.features.house.data.InMemoryHouseRepository
import com.cachecrout.app.features.house.domain.HouseCodeGenerator
import com.cachecrout.app.features.house.domain.HouseJoinResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * S2-01 — À COMPLÉTER : `InMemoryHouseRepository` (créer, rejoindre, maison de démo 4827).
 */
class HouseRepositoryTest {

    private fun repository() = InMemoryHouseRepository(HouseCodeGenerator(Random(1)))

    @Test
    fun au_depart_aucune_maison_courante() = runTest {
        assertNull(repository().currentHouse().first())
    }

    @Test
    fun creer_puis_entrer_rend_la_maison_courante() = runTest {
        val repo = repository()
        val house = repo.createHouse("Coloc des Lilas")
        assertEquals("Coloc des Lilas", house.name)
        assertEquals(4, house.code.length)
        // Créer ne suffit pas : l'écran de succès doit pouvoir afficher le code avant l'entrée.
        assertNull("créer ne doit pas rendre la maison courante", repo.currentHouse().first())
        repo.enter(house.code)
        assertEquals(house, repo.currentHouse().first())
    }

    @Test
    fun rejoindre_le_code_de_demo_fonctionne() = runTest {
        val repo = repository()
        val result = repo.joinHouse("4827")
        assertTrue(result is HouseJoinResult.Success)
        assertEquals("Coloc des Lilas", (result as HouseJoinResult.Success).house.name)
        assertEquals(result.house, repo.currentHouse().first())
    }

    @Test
    fun entrer_avec_un_code_inconnu_ne_change_rien() = runTest {
        val repo = repository()
        repo.enter("9999")
        assertNull(repo.currentHouse().first())
    }

    @Test
    fun rejoindre_un_code_inconnu_echoue() = runTest {
        assertEquals(HouseJoinResult.NotFound, repository().joinHouse("1111"))
    }
}
