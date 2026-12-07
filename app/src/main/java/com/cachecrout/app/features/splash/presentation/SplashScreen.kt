package com.cachecrout.app.features.splash.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.CacheCroutText
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Spacing

/**
 * Écran de lancement de marque, affiché tant que `RootViewModel` renvoie `StartDestination.Loading`.
 *
 * PÉDAGO : Android affiche d'abord le splash système (`Theme.CacheCrout.Splash` +
 * `installSplashScreen()`), puis ce composable prend le relais tant qu'on ne connaît pas la
 * destination de départ. Le relais est invisible pour l'utilisateur : même fond, même pictogramme.
 */
@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterVertically),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_mark),
            contentDescription = null,
            modifier = Modifier.size(96.dp),
        )
        Text(
            text = stringResource(R.string.app_name),
            style = CacheCroutText.wordmark,
            color = cs.primary,
        )
    }
}

@Preview(name = "Splash – clair", showBackground = true)
@Preview(name = "Splash – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SplashPreview() {
    CacheCroutTheme { SplashScreen() }
}
