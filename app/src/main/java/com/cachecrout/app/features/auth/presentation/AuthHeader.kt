package com.cachecrout.app.features.auth.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.AuthHeroShape
import com.cachecrout.app.ui.theme.CacheCroutText
import com.cachecrout.app.ui.theme.Spacing

/**
 * Bandeau d'authentification (composant « à créer » du kit) : rectangle arrondi en bas
 * (`AuthHeroShape`, 32 dp), 144 dp de haut, fond `primaryContainer`, pictogramme 56 dp +
 * nom de marque, texte `onPrimaryContainer`. Inclut l'inset de barre d'état (`statusBarsPadding`).
 */
@Composable
fun AuthHeader(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(144.dp)
            .background(cs.primaryContainer, AuthHeroShape)
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.smPlus, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_mark),
            contentDescription = null,
            modifier = Modifier.size(56.dp).clearAndSetSemantics { },
        )
        Text(
            text = stringResource(R.string.app_name),
            style = CacheCroutText.wordmark,
            color = cs.onPrimaryContainer,
        )
    }
}
