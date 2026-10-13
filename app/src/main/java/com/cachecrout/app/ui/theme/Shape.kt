package com.cachecrout.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/*
 * Rayons de la direction « Fournil » (plus doux que les défauts M3).
 *  extraSmall  8 dp : case à cocher, petits tags
 *  small      12 dp : snackbar (16 dp en pratique, voir Feedback.kt), badges larges
 *  medium     20 dp : champs, cartes d'article/courses, touches, tuiles du code
 *  large      28 dp : bottom sheet (haut), dialogue, cartes « héros » (choix de maison, code, détail)
 *  extraLarge 36 dp : fonds d'illustration en tuile
 *  Boutons, puces, barre de recherche, FAB, badges : forme pleine (CircleShape / RoundedCornerShape(50)).
 */
val CacheCroutShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

val FullShape = CircleShape
val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val AuthHeroShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
/** Bulle reçue : 20/20/20/6. Bulle envoyée : 20/20/6/20. */
val BubbleReceivedShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp)
val BubbleSentShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 6.dp, bottomStart = 20.dp)
val SnackbarShape = RoundedCornerShape(16.dp)
