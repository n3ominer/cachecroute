package com.cachecrout.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.CacheCroutText

/**
 * Affiche une illustration ou un objet (VectorDrawable ill_* / obj_*). Les variantes sombres sont dans res/drawable-night :
 * Android choisit la bonne SANS code. Purement décoratives par défaut (le titre de l'écran porte le sens).
 * Ne JAMAIS teinter (pas de `colorFilter`) : les couleurs des objets ne changent pas entre les thèmes, seul le halo change.
 */
@Composable
fun Illustration(@DrawableRes id: Int, size: Dp, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val m = modifier.size(size)
    Image(
        painter = painterResource(id),
        contentDescription = contentDescription,
        modifier = if (contentDescription == null) m.clearAndSetSemantics { } else m,
    )
}

/** Logo horizontal : pictogramme toast 80 → `markSize` + « Cache » (onBackground) « Crout » (primary), serif. */
@Composable
fun CacheCroutLogo(
    modifier: Modifier = Modifier,
    markSize: Dp = 56.dp,
    @DrawableRes mark: Int = R.drawable.ic_logo_mark,
    cacheColor: Color = MaterialTheme.colorScheme.onBackground,
    croutColor: Color = MaterialTheme.colorScheme.primary,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(painterResource(mark), contentDescription = null, modifier = Modifier.size(markSize))
        Text(
            androidx.compose.ui.text.buildAnnotatedString {
                pushStyle(androidx.compose.ui.text.SpanStyle(color = cacheColor)); append("Cache"); pop()
                pushStyle(androidx.compose.ui.text.SpanStyle(color = croutColor)); append("Crout"); pop()
            },
            style = CacheCroutText.wordmark,
        )
    }
}

/**
 * Avatar rond : `size` dp, fond = rôle de couleur du membre (primaryContainer, secondaryContainer, tertiaryContainer,
 * surfaceContainerHighest), contenu = objet réduit (obj_pain, obj_tomate, obj_oeuf, obj_bocal) à 78 % du diamètre,
 * ou l'emoji choisi par l'utilisateur. Tailles : 32 (chat), 36 (pile d'avatars, contour background 2 dp), 40 (historique),
 * 48 (membres), 56 (profil).
 */
@Composable
fun MemberAvatar(@DrawableRes obj: Int, background: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).background(background, CircleShape), contentAlignment = Alignment.Center) {
        Image(painterResource(obj), contentDescription = null, modifier = Modifier.size(size * 0.78f))
    }
}
