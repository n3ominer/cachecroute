package com.cachecrout.app.features.house.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cachecrout.app.R
import com.cachecrout.app.ui.components.CcButton
import com.cachecrout.app.ui.components.CcSmallTopBar
import com.cachecrout.app.ui.components.CcTextField
import com.cachecrout.app.ui.components.Illustration
import com.cachecrout.app.ui.theme.CacheCroutTheme
import com.cachecrout.app.ui.theme.Dimens
import com.cachecrout.app.ui.theme.Spacing

/** Écran 08a — créer une maison (nom + compteur), CTA en bas. */
@Composable
fun CreateHouseScreen(
    onBack: () -> Unit,
    onCreated: (code: String, name: String) -> Unit,
    viewModel: CreateHouseViewModel = hiltViewModel(),
) {
    val name by viewModel.name.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.created.collect { house -> onCreated(house.code, house.name) }
    }
    CreateHouseContent(
        name = name,
        onNameChange = viewModel::onNameChange,
        onBack = onBack,
        onCreate = viewModel::createHouse,
    )
}

@Composable
private fun CreateHouseContent(
    name: String,
    onNameChange: (String) -> Unit,
    onBack: () -> Unit,
    onCreate: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        CcSmallTopBar(title = stringResource(R.string.house_create_screen_title), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(Spacing.md))
            Illustration(R.drawable.obj_maison, size = 140.dp)
            Spacer(Modifier.height(Spacing.lg))
            Text(
                stringResource(R.string.house_name_question),
                style = MaterialTheme.typography.headlineMedium,
                color = cs.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.sm))
            Text(
                stringResource(R.string.house_name_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.lg))
            CcTextField(
                value = name,
                onValueChange = onNameChange,
                label = stringResource(R.string.field_house_name),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                leadingIcon = R.drawable.ic_house,
                supportingText = stringResource(R.string.helper_counter, name.length, CreateHouseViewModel.MAX_NAME),
            )
        }
        CcButton(
            text = stringResource(R.string.action_create_house),
            onClick = onCreate,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.lg),
            height = Dimens.buttonHeightHero,
            enabled = name.isNotBlank(),
        )
    }
}

@Preview(name = "Créer maison – clair", showBackground = true)
@Preview(name = "Créer maison – sombre", showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CreateHousePreview() {
    CacheCroutTheme { CreateHouseContent(name = "Coloc des Lilas", onNameChange = {}, onBack = {}, onCreate = {}) }
}
