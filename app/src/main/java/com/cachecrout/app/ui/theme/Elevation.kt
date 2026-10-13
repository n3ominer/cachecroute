package com.cachecrout.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Élévations : on n'utilise PAS l'élévation tonale M3 (surfaceTint est transparent).
 * Les niveaux sont exprimés par une couleur de surface (surfaceContainer*) + une ombre teintée.
 *
 *  Niveau 0  0 dp  fond, barres, navigation
 *  Niveau 1  2 dp  cartes (stock, courses, réglages, membres), boutons « héros »
 *  Niveau 2  6 dp  FAB, snackbar posé au-dessus d'une liste
 *  Niveau 3  8 dp  dialogue, bottom sheet
 *
 * Les lignes « cochées » ou « épuisées » sont plates (surfaceVariant, sans ombre).
 */
object Elevation {
    val flat: Dp = 0.dp
    val card: Dp = 2.dp
    val fab: Dp = 6.dp
    val modal: Dp = 8.dp
}

/** Ombre chaude : brun en clair, noir en sombre (rôle cacheCrout.shadowTint). */
@androidx.compose.runtime.Composable
fun Modifier.ccShadow(elevation: Dp, shape: Shape): Modifier {
    val tint = MaterialTheme.cacheCrout.shadowTint
    return this.shadow(elevation = elevation, shape = shape, ambientColor = tint, spotColor = tint)
}
