package com.cachecrout.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.CacheCroutText
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Elevation
import com.cachecrout.app.ui.theme.ccShadow
import com.cachecrout.app.ui.theme.useReducedMotion

/** États d'une tuile du code. */
enum class PinTileState { Empty, Active, Filled, Done, Error }

/**
 * Tuile du code d'invitation : 64 × 80 dp, rayon medium, chiffre serif 44/52.
 *  - Empty  : surfaceContainerHigh, sans contour.
 *  - Active : background + contour primary 2,5 dp + curseur clignotant (barre 2 × 32 dp primary, 1 s).
 *  - Filled : surfaceContainerLow + contour outline 2 dp + ombre niveau 1.
 *  - Done   : code complet — comme Filled avec contour primary 2,5 dp.
 *  - Error  : errorContainer + contour error 2,5 dp, chiffre onErrorContainer.
 */
@Composable
fun PinTile(char: Char?, state: PinTileState, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val base = modifier.size(Dimens.pinTileWidth, Dimens.pinTileHeight)
    val styled = when (state) {
        PinTileState.Empty -> base.background(cs.surfaceContainerHigh, shape)
        PinTileState.Active -> base.background(cs.background, shape).border(2.5.dp, cs.primary, shape)
        PinTileState.Filled -> base.ccShadow(Elevation.card, shape).background(cs.surfaceContainerLow, shape).border(2.dp, cs.outline, shape)
        PinTileState.Done -> base.ccShadow(Elevation.card, shape).background(cs.surfaceContainerLow, shape).border(2.5.dp, cs.primary, shape)
        PinTileState.Error -> base.background(cs.errorContainer, shape).border(2.5.dp, cs.error, shape)
    }
    Box(styled, contentAlignment = Alignment.Center) {
        if (char != null) {
            Text(char.toString(), style = CacheCroutText.pinDigit, color = if (state == PinTileState.Error) cs.onErrorContainer else cs.onBackground)
        } else if (state == PinTileState.Active) {
            BlinkingCursor()
        }
    }
}

@Composable
private fun BlinkingCursor() {
    val cs = MaterialTheme.colorScheme
    val alpha = if (useReducedMotion()) 1f else rememberInfiniteTransition(label = "cursor").animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 500), RepeatMode.Reverse), label = "cursorAlpha",
    ).value
    Box(Modifier.size(2.dp, 32.dp).alpha(alpha).background(cs.primary))
}

/** Rangée de 4 tuiles (gap 12 dp). `hasError` colore toutes les tuiles ; à accompagner de ErrorShake (voir HANDOFF-UI). */
@Composable
fun PinRow(code: String, hasError: Boolean, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.a11y_pin_entered, code.length)
    Row(
        modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(4) { i ->
            val c = code.getOrNull(i)
            val state = when {
                hasError -> PinTileState.Error
                c != null && code.length == 4 -> PinTileState.Done
                c != null -> PinTileState.Filled
                i == code.length -> PinTileState.Active
                else -> PinTileState.Empty
            }
            PinTile(c, state)
        }
    }
}

/**
 * Pavé numérique maison (3 colonnes, gap 12 dp, touches 68 dp de haut, rayon medium, chiffres serif 30/36).
 * Dernière ligne : « effacer » (sans fond) · 0 · « valider ».
 * « Valider » est désactivé (surfaceContainerHigh, coche outline) tant que le code n'a pas 4 chiffres, puis primary.
 * N'utilise pas le clavier système : le champ n'est jamais focalisable, ce pavé pilote l'état.
 */
@Composable
fun NumericKeypad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val keyMod = Modifier.height(Dimens.keypadKeyHeight)
    val backspaceLabel = stringResource(R.string.a11y_backspace)
    val confirmLabel = stringResource(R.string.a11y_confirm_code)
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { d ->
                    Box(
                        Modifier.weight(1f).then(keyMod).background(cs.surfaceContainerHigh, shape).clickable { onDigit(d) }
                            .semantics { contentDescription = d.toString() },
                        contentAlignment = Alignment.Center,
                    ) { Text(d.toString(), style = CacheCroutText.keypadDigit, color = cs.onBackground) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.weight(1f).then(keyMod).clip(shape).clickable(onClick = onBackspace)
                    .semantics { contentDescription = backspaceLabel },
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(R.drawable.ic_backspace), null, tint = cs.onSurfaceVariant, modifier = Modifier.size(28.dp)) }
            Box(
                Modifier.weight(1f).then(keyMod).background(cs.surfaceContainerHigh, shape).clickable { onDigit('0') }
                    .semantics { contentDescription = "0" },
                contentAlignment = Alignment.Center,
            ) { Text("0", style = CacheCroutText.keypadDigit, color = cs.onBackground) }
            Box(
                Modifier.weight(1f).then(keyMod)
                    .background(if (confirmEnabled) cs.primary else cs.surfaceContainerHigh, shape)
                    .then(if (confirmEnabled) Modifier.clickable(onClick = onConfirm) else Modifier)
                    .semantics { contentDescription = confirmLabel },
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(R.drawable.ic_check), null, tint = if (confirmEnabled) cs.onPrimary else cs.outline, modifier = Modifier.size(28.dp)) }
        }
    }
}
