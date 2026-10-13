package com.cachecrout.app.features.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import com.cachecrout.app.R
import com.cachecrout.app.ui.components.CcButton
import com.cachecrout.app.ui.components.CcButtonKind
import com.cachecrout.app.ui.components.CcPasswordField
import com.cachecrout.app.ui.components.CcTextField
import com.cachecrout.app.ui.components.ErrorCard
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Spacing

/**
 * Écran de Connexion. Les 5 états (vide / rempli / erreur de champ / erreur globale / chargement)
 * sont produits par le MÊME `AuthUiState`.
 */
@Composable
fun LoginScreen(
    onNavigateToSignup: () -> Unit,
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.authenticated.collect { onAuthenticated() }
    }
    LoginContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::submitLogin,
        onNavigateToSignup = onNavigateToSignup,
    )
}

@Composable
internal fun LoginContent(
    state: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNavigateToSignup: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding(),
    ) {
        AuthHeader()
        Column(modifier = Modifier.padding(horizontal = Spacing.lg)) {
            Spacer(Modifier.height(Spacing.lg))
            Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineLarge, color = cs.onBackground)
            Spacer(Modifier.height(Spacing.xs))
            Text(stringResource(R.string.login_subtitle), style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(Spacing.lg))

            if (state.globalError != null) {
                ErrorCard(message = stringResource(state.globalError))
                Spacer(Modifier.height(Spacing.md))
            }

            CcTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.field_email),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = R.drawable.ic_mail,
                isError = state.emailError != null,
                supportingText = state.emailError?.let { stringResource(it) },
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(Spacing.md))
            CcPasswordField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.field_password),
                modifier = Modifier.fillMaxWidth(),
                isError = state.passwordError != null,
                supportingText = state.passwordError?.let { stringResource(it) },
                enabled = !state.isLoading,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                CcButton(stringResource(R.string.action_forgot_password), onClick = {}, kind = CcButtonKind.Text)
            }
            Spacer(Modifier.height(Spacing.sm))
            CcButton(
                text = stringResource(if (state.isLoading) R.string.action_login_loading else R.string.action_login),
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                loading = state.isLoading,
            )
            Spacer(Modifier.height(Spacing.lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.login_footer_question), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                CcButton(stringResource(R.string.login_footer_action), onClick = onNavigateToSignup, kind = CcButtonKind.Text, horizontalPadding = Spacing.sm)
            }
            Spacer(Modifier.height(Spacing.lg))
        }
    }
}

@Preview(name = "Connexion – clair", showBackground = true)
@Preview(name = "Connexion – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginPreview() {
    CacheCroutTheme {
        LoginContent(AuthUiState(email = "thomas@foyer.fr"), {}, {}, {}, {})
    }
}

@Preview(name = "Connexion – erreur globale", showBackground = true)
@Composable
private fun LoginErrorPreview() {
    CacheCroutTheme {
        LoginContent(AuthUiState(email = "thomas@foyer.fr", globalError = R.string.err_login_global), {}, {}, {}, {})
    }
}
