package com.cachecrout.app.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.features.auth.presentation.AuthUiState
import com.cachecrout.app.features.auth.presentation.LoginContent
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Spacing

/**
 * Page de DÉMONSTRATION (build debug uniquement) : affiche les 5 états de l'écran de Connexion
 * les uns sous les autres, pour la correction en classe. Pas de ViewModel : on injecte des
 * `AuthUiState` figés.
 */
class AuthStatesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CacheCroutTheme {
                val states = listOf(
                    "1 · Vide" to AuthUiState(),
                    "2 · Rempli" to AuthUiState(email = "thomas@foyer.fr", password = "motdepasse1"),
                    "3 · Erreur de champ" to AuthUiState(email = "thomas", emailError = R.string.err_email_invalid),
                    "4 · Erreur globale" to AuthUiState(email = "thomas@foyer.fr", globalError = R.string.err_login_global),
                    "5 · Chargement" to AuthUiState(email = "thomas@foyer.fr", password = "motdepasse1", isLoading = true),
                )
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    states.forEach { (label, state) ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(Spacing.md),
                        )
                        Box(Modifier.fillMaxWidth().height(620.dp)) {
                            LoginContent(state = state, onEmailChange = {}, onPasswordChange = {}, onSubmit = {}, onNavigateToSignup = {})
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
