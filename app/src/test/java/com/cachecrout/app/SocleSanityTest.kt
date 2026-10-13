package com.cachecrout.app

import com.cachecrout.app.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Test « fumée » du socle : vérifie que le module de test compile et tourne, et que le design
 * system de base est présent. Les vraies features apportent leurs propres tests.
 */
class SocleSanityTest {

    @Test
    fun themeMode_expose_les_trois_modes() {
        assertEquals(3, ThemeMode.entries.size)
    }
}
