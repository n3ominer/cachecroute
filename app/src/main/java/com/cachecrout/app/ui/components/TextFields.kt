package com.cachecrout.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R

/**
 * Champ de saisie : OutlinedTextField, rayon medium (20 dp), hauteur 56 dp, libellé flottant 12/16.
 * États : normal (contour outline) · focus (contour primary) · erreur (contour error + message avec icône alerte) ·
 * désactivé (opacité 60 % via les couleurs M3). L'icône de tête (24 dp) prend la couleur du libellé quand le champ est actif.
 *
 * Écart toléré : les contours M3 sont fixes à 1 dp (repos) / 2 dp (focus). La maquette montre 1,5 / 2,5 dp ;
 * ne pas réimplémenter le champ pour 0,5 dp.
 * Le message d'erreur est annoncé (liveRegion polite) sans déplacer le focus.
 */
@Composable
fun CcTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIcon: Int? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val cs = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.defaultMinSize(minHeight = 56.dp),
        enabled = enabled,
        singleLine = singleLine,
        isError = isError,
        label = { Text(label) },
        textStyle = MaterialTheme.typography.bodyLarge,
        leadingIcon = leadingIcon?.let { id -> { Icon(painterResource(id), contentDescription = null, modifier = Modifier.size(24.dp)) } },
        trailingIcon = trailingContent,
        supportingText = supportingText?.let { msg ->
            {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.semantics { if (isError) liveRegion = LiveRegionMode.Polite }) {
                    if (isError) {
                        Icon(painterResource(R.drawable.ic_alert), contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(msg, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = cs.onBackground, unfocusedTextColor = cs.onBackground,
            focusedBorderColor = cs.primary, unfocusedBorderColor = cs.outline, disabledBorderColor = cs.outlineVariant,
            errorBorderColor = cs.error,
            focusedLabelColor = cs.primary, unfocusedLabelColor = cs.onSurfaceVariant, errorLabelColor = cs.error,
            focusedLeadingIconColor = cs.primary, unfocusedLeadingIconColor = cs.onSurfaceVariant, errorLeadingIconColor = cs.error,
            focusedSupportingTextColor = cs.onSurfaceVariant, unfocusedSupportingTextColor = cs.onSurfaceVariant, errorSupportingTextColor = cs.error,
            cursorColor = cs.primary, errorCursorColor = cs.error,
        ),
    )
}

/**
 * Champ mot de passe : icône cadenas + bouton œil (48 dp) en fin de champ.
 * Le masquage passe par VisualTransformation ; le bouton annonce « Afficher / Masquer le mot de passe ».
 */
@Composable
fun CcPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    CcTextField(
        value = value, onValueChange = onValueChange, label = label, modifier = modifier,
        leadingIcon = R.drawable.ic_lock, supportingText = supportingText, isError = isError, enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingContent = {
            CcIconButton(
                icon = if (visible) R.drawable.ic_eye_off else R.drawable.ic_eye,
                contentDescription = stringResource(if (visible) R.string.a11y_hide_password else R.string.a11y_show_password),
                onClick = { visible = !visible },
            )
        },
    )
}
