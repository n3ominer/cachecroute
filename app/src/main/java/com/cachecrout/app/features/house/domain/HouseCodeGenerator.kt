package com.cachecrout.app.features.house.domain

import kotlin.random.Random
import javax.inject.Inject

/**
 * Génère un code d'invitation à 4 chiffres, **sans doublon** avec les codes existants.
 *
 * PÉDAGO : on injecte la source d'aléa (`Random`). En production c'est `Random.Default` ; dans les
 * tests on passe un `Random(graine)` pour obtenir une suite PRÉVISIBLE et vérifier le comportement.
 */
class HouseCodeGenerator @Inject constructor(
    private val random: Random,
) {
    fun generate(existingCodes: Set<String>): String {
        var code: String
        do {
            code = (1..4).joinToString("") { random.nextInt(0, 10).toString() }
        } while (code in existingCodes)
        return code
    }
}
