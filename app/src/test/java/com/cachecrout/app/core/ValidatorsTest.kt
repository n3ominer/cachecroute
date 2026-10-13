package com.cachecrout.app.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * S1-05 — À COMPLÉTER : passe au vert quand `Validators` est correct.
 */
class ValidatorsTest {

    @Test fun email_valide() {
        assertTrue(Validators.isValidEmail("thomas@foyer.fr"))
        assertTrue(Validators.isValidEmail("  margaux@coloc.io  ")) // espaces de bord tolérés
    }

    @Test fun email_invalide() {
        assertFalse(Validators.isValidEmail(""))
        assertFalse(Validators.isValidEmail("thomas"))
        assertFalse(Validators.isValidEmail("thomas@foyer"))
        assertFalse(Validators.isValidEmail("a @b.c"))
    }

    @Test fun mot_de_passe_min_8() {
        assertFalse(Validators.isValidPassword("court"))
        assertTrue(Validators.isValidPassword("motdepasse1"))
    }

    @Test fun confirmation_identique() {
        assertTrue(Validators.passwordsMatch("motdepasse1", "motdepasse1"))
        assertFalse(Validators.passwordsMatch("motdepasse1", "autre"))
        assertFalse(Validators.passwordsMatch("", ""))
    }

    @Test fun pseudo_non_vide_max_30() {
        assertTrue(Validators.isValidPseudo("Thomas"))
        assertFalse(Validators.isValidPseudo("   "))
        assertFalse(Validators.isValidPseudo("x".repeat(31)))
    }
}
