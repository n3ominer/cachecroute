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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cachecrout.app.R
import com.cachecrout.app.ui.components.CcButton
import com.cachecrout.app.ui.components.CcButtonKind
import com.cachecrout.app.ui.components.CcPasswordField
import com.cachecrout.app.ui.components.CcTextField
import com.cachecrout.app.ui.components.ErrorCard
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Spacing

/** Écran d'Inscription. Mêmes zones que la Connexion, 4 champs. Même `AuthUiState`. */
@Composable
fun SignupScreen(
    onNavigateToLogin: () -> Unit,
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.authenticated.collect { onAuthenticated() }
    }
    SignupContent(
        state = state,
        onPseudoChange = viewModel::onPseudoChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmChange = viewModel::onConfirmChange,
        onSubmit = viewModel::submitSignup,
        onNavigateToLogin = onNavigateToLogin,
    )
}

@Composable
private fun SignupContent(
    state: AuthUiState,
    onPseudoChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNavigateToLogin: () -> Unit,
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
            Text(stringResource(R.string.signup_title), style = MaterialTheme.typography.headlineLarge, color = cs.onBackground)
            Spacer(Modifier.height(Spacing.lg))

            if (state.globalError != null) {
                ErrorCard(message = stringResource(state.globalError))
                Spacer(Modifier.height(Spacing.md))
            }

            CcTextField(
                value = state.pseudo,
                onValueChange = onPseudoChange,
                label = stringResource(R.string.field_username),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = R.drawable.ic_user,
                isError = state.pseudoError != null,
                supportingText = state.pseudoError?.let { stringResource(it) } ?: stringResource(R.string.helper_username),
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            Spacer(Modifier.height(Spacing.md))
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
                supportingText = state.passwordError?.let { stringResource(it) } ?: stringResource(R.string.helper_password_min),
                enabled = !state.isLoading,
            )
            Spacer(Modifier.height(Spacing.md))
            CcPasswordField(
                value = state.confirmPassword,
                onValueChange = onConfirmChange,
                label = stringResource(R.string.field_confirm_password),
                modifier = Modifier.fillMaxWidth(),
                isError = state.confirmError != null,
                supportingText = state.confirmError?.let { stringResource(it) },
                enabled = !state.isLoading,
            )
            Spacer(Modifier.height(Spacing.lg))
            CcButton(
                text = stringResource(if (state.isLoading) R.string.action_signup_loading else R.string.action_signup),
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
                Text(stringResource(R.string.signup_footer_question), style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                CcButton(stringResource(R.string.signup_footer_action), onClick = onNavigateToLogin, kind = CcButtonKind.Text, horizontalPadding = Spacing.sm)
            }
            Spacer(Modifier.height(Spacing.lg))
        }
    }
}

@Preview(name = "Inscription – clair", showBackground = true)
@Preview(name = "Inscription – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SignupPreview() {
    CacheCroutTheme {
        SignupContent(AuthUiState(pseudo = "Margaux"), {}, {}, {}, {}, {}, {})
    }
}
