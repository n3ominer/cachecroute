package com.cachecrout.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.ScrimAlphaDark
import com.cachecrout.app.ui.theme.ScrimAlphaLight
import com.cachecrout.app.ui.theme.SheetShape

/**
 * Dialogue de confirmation (ex. « Se déconnecter ? ») : AlertDialog, rayon large (28 dp), fond surfaceContainerHigh,
 * icône dans un disque 56 dp (errorContainer / onErrorContainer pour une action destructive), titre headlineSmall centré,
 * texte bodyMedium onSurfaceVariant, actions alignées à droite : Text « Annuler » puis Danger « Se déconnecter » (48 dp).
 * Voile derrière : scrim à 45 % (clair) / 60 % (sombre) — géré par le Dialog M3.
 */
@Composable
fun CcConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    @DrawableRes icon: Int,
    destructive: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = cs.surfaceContainerHigh,
        icon = {
            Box(
                Modifier.size(56.dp).background(if (destructive) cs.errorContainer else cs.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), null, tint = if (destructive) cs.onErrorContainer else cs.onPrimaryContainer, modifier = Modifier.size(26.dp))
            }
        },
        title = { Text(title, style = MaterialTheme.typography.headlineSmall, color = cs.onBackground, textAlign = TextAlign.Center) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, textAlign = TextAlign.Center) },
        confirmButton = {
            CcButton(confirmLabel, onConfirm, kind = if (destructive) CcButtonKind.Danger else CcButtonKind.Primary, height = Dimens.buttonHeightDialog, horizontalPadding = 20.dp)
        },
        dismissButton = {
            CcButton(dismissLabel, onDismiss, kind = CcButtonKind.Text, height = Dimens.buttonHeightDialog, horizontalPadding = 16.dp)
        },
    )
}

/**
 * Bottom sheet modale (« Ajouter un article ») : rayon haut 28 dp, fond surfaceContainerLow, poignée 32 × 4 dp outline,
 * voile scrim 45 % / 60 %, contenu défilant, actions collées en bas (padding 24 dp).
 * Le sheet occupe presque toute la hauteur (haut du sheet ≈ 72 dp sous le haut de l'écran).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CcBottomSheet(
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SheetShape,
        containerColor = cs.surfaceContainerLow,
        tonalElevation = 0.dp,
        scrimColor = cs.scrim.copy(alpha = if (cs.background.luminance() < 0.5f) ScrimAlphaDark else ScrimAlphaLight),
        dragHandle = {
            Box(Modifier.padding(top = 12.dp, bottom = 8.dp).size(width = 32.dp, height = 4.dp).background(cs.outline, CircleShape))
        },
        content = { content() },
    )
}
