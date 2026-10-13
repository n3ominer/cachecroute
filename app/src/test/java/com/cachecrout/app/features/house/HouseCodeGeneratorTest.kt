package com.cachecrout.app.features.house

import com.cachecrout.app.features.house.domain.HouseCodeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * S2-01 — À COMPLÉTER : générateur de code à 4 chiffres, sans doublon.
 */
class HouseCodeGeneratorTest {

    @Test
    fun genere_quatre_chiffres() {
        val generator = HouseCodeGenerator(Random(42))
        val code = generator.generate(emptySet())
        assertEquals("doit faire 4 caractères", 4, code.length)
        assertTrue("doit être composé de chiffres", code.all { it.isDigit() })
    }

    @Test
    fun deterministe_avec_une_graine() {
        // Même graine ⇒ même suite ⇒ même premier code.
        val a = HouseCodeGenerator(Random(7)).generate(emptySet())
        val b = HouseCodeGenerator(Random(7)).generate(emptySet())
        assertEquals(a, b)
    }

    @Test
    fun evite_les_doublons() {
        // On interdit le premier code que cette graine produirait : le générateur doit en choisir un autre.
        val firstCode = HouseCodeGenerator(Random(7)).generate(emptySet())
        val code = HouseCodeGenerator(Random(7)).generate(setOf(firstCode))
        assertNotEquals(firstCode, code)
        assertEquals(4, code.length)
    }
}
