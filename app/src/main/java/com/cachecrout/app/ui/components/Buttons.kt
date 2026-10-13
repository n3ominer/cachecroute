package com.cachecrout.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.FullShape

/** Variantes de bouton. Voir HANDOFF-UI § Boutons. */
enum class CcButtonKind {
    /** Action principale de l'écran (une seule par écran). */
    Primary,
    /** Action secondaire « forte » (Réessayer, Partager). */
    Tonal,
    /** Action neutre (Copier). */
    Outlined,
    /** Contour primary (sur fond primaryContainer). */
    OutlinedPrimary,
    /** Action destructive douce (Se déconnecter dans Réglages). */
    OutlinedError,
    /** Action tertiaire (Passer, Annuler, Mot de passe oublié). */
    Text,
    /** Confirmation destructive dans un dialogue. */
    Danger,
}

/**
 * Bouton CacheCrout : forme pleine, libellé labelLarge (16/24 Bold), hauteur 52 dp (56 dp pour les CTA plein écran,
 * 48 dp dans un dialogue), icône 20 dp optionnelle à gauche.
 * `loading = true` : spinner 20 dp à la place de l'icône, clics ignorés, annoncé « occupé » aux lecteurs d'écran.
 * L'état désactivé (surfaceContainerHigh / onSurfaceVariant) sert aux CTA dont le formulaire est incomplet
 * (ex. valider un code de moins de 4 chiffres).
 */
@Composable
fun CcButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: CcButtonKind = CcButtonKind.Primary,
    @DrawableRes icon: Int? = null,
    loading: Boolean = false,
    enabled: Boolean = true,
    height: Dp = Dimens.buttonHeight,
    horizontalPadding: Dp = 24.dp,
) {
    val cs = MaterialTheme.colorScheme
    val busyLabel = stringResource(R.string.a11y_busy)
    val padding = PaddingValues(horizontal = horizontalPadding)
    val (container, content) = when (kind) {
        CcButtonKind.Primary -> cs.primary to cs.onPrimary
        CcButtonKind.Tonal -> cs.primaryContainer to cs.onPrimaryContainer
        CcButtonKind.Danger -> cs.error to cs.onError
        CcButtonKind.Outlined -> Color.Transparent to cs.onBackground
        CcButtonKind.OutlinedPrimary -> Color.Transparent to cs.primary
        CcButtonKind.OutlinedError -> Color.Transparent to cs.error
        CcButtonKind.Text -> Color.Transparent to cs.primary
    }
    val colors = ButtonDefaults.buttonColors(
        containerColor = container, contentColor = content,
        disabledContainerColor = cs.surfaceContainerHigh, disabledContentColor = cs.onSurfaceVariant,
    )
    val base = modifier
        .defaultMinSize(minHeight = height)
        .height(height)
        .semantics { if (loading) stateDescription = busyLabel }
    val safeClick = { if (!loading) onClick() }
    val label: @Composable () -> Unit = {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            when {
                loading -> {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp, color = content)
                    Spacer(Modifier.width(8.dp))
                }
                icon != null -> {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
            }
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
    when (kind) {
        CcButtonKind.Outlined, CcButtonKind.OutlinedPrimary, CcButtonKind.OutlinedError -> {
            val border = when (kind) {
                CcButtonKind.OutlinedPrimary -> cs.primary
                CcButtonKind.OutlinedError -> cs.error
                else -> cs.outline
            }
            OutlinedButton(
                onClick = safeClick, modifier = base, enabled = enabled, shape = FullShape, colors = colors,
                border = BorderStroke(1.5.dp, if (enabled) border else cs.outlineVariant), contentPadding = padding, content = { label() },
            )
        }
        CcButtonKind.Text -> TextButton(
            onClick = safeClick, modifier = base, enabled = enabled, shape = FullShape, colors = colors,
            contentPadding = padding, content = { label() },
        )
        else -> Button(
            onClick = safeClick, modifier = base, enabled = enabled, shape = FullShape, colors = colors,
            contentPadding = padding, content = { label() },
        )
    }
}

/**
 * Bouton icône 48 × 48 dp (zone tactile minimale), fond optionnel (`containerColor`).
 * contentDescription OBLIGATOIRE : les icônes seules n'ont pas de libellé visible.
 */
@Composable
fun CcIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = Color.Transparent,
    size: Dp = Dimens.touchTarget,
    iconSize: Dp = 24.dp,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(size),
        colors = IconButtonDefaults.iconButtonColors(containerColor = containerColor, contentColor = tint),
    ) {
        Icon(painterResource(icon), contentDescription = contentDescription, modifier = Modifier.size(iconSize))
    }
}
