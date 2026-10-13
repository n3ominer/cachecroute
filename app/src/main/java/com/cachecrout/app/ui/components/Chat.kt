package com.cachecrout.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.cachecrout.app.R
import com.cachecrout.app.ui.theme.BubbleReceivedShape
import com.cachecrout.app.ui.theme.BubbleSentShape
import com.cachecrout.app.ui.theme.FullShape

/** État d'envoi d'un message de l'utilisateur. */
enum class SendStatus { Sent, Sending, Failed }

/** Séparateur de date (« Aujourd'hui », « Hier ») : pastille surfaceContainerHigh centrée, labelSmall onSurfaceVariant. */
@Composable
fun DateSeparator(text: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Box(modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = cs.onSurfaceVariant,
            modifier = Modifier.background(cs.surfaceContainerHigh, FullShape).padding(horizontal = 12.dp, vertical = 4.dp))
    }
}

/**
 * Bulle reçue : surfaceContainerHigh / onBackground, rayons 20/20/20/6, largeur max 252 dp, texte 16/22.
 * Avatar 32 dp à gauche (aligné en bas), nom de l'auteur en labelSmall onSurfaceVariant au-dessus, heure en dessous.
 */
@Composable
fun ChatBubbleReceived(author: String, text: String, time: String, avatar: @Composable () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        avatar()
        Column(Modifier.widthIn(max = 252.dp)) {
            Text(author, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, bottom = 2.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge, color = cs.onBackground,
                modifier = Modifier.background(cs.surfaceContainerHigh, BubbleReceivedShape).padding(horizontal = 14.dp, vertical = 10.dp))
            Text(time, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, top = 2.dp))
        }
    }
}

/**
 * Bulle envoyée : primary / onPrimary, rayons 20/20/6/20, alignée à droite.
 *  - Sent    : heure + coche 12 dp sous la bulle.
 *  - Sending : bulle à 72 % d'opacité, « Envoi… » + spinner 12 dp.
 *  - Failed  : fond background + contour error 2 dp, texte onBackground ; sous la bulle « Échec de l'envoi » (error)
 *              et bouton « Réessayer » (errorContainer, 32 dp de haut, zone tactile étendue à 48 dp).
 */
@Composable
fun ChatBubbleSent(text: String, time: String, status: SendStatus, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.End) {
        Column(Modifier.widthIn(max = 252.dp), horizontalAlignment = Alignment.End) {
            val bubble = when (status) {
                SendStatus.Failed -> Modifier.background(cs.background, BubbleSentShape).border(2.dp, cs.error, BubbleSentShape)
                SendStatus.Sending -> Modifier.alpha(0.72f).background(cs.primary, BubbleSentShape)
                SendStatus.Sent -> Modifier.background(cs.primary, BubbleSentShape)
            }
            Text(text, style = MaterialTheme.typography.bodyLarge, color = if (status == SendStatus.Failed) cs.onBackground else cs.onPrimary,
                modifier = bubble.padding(horizontal = 14.dp, vertical = 10.dp))
            when (status) {
                SendStatus.Sent -> Row(Modifier.padding(top = 2.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(time, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Icon(painterResource(R.drawable.ic_check), null, tint = cs.onSurfaceVariant, modifier = Modifier.size(12.dp))
                }
                SendStatus.Sending -> Row(Modifier.padding(top = 2.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 2.dp, color = cs.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.chat_sending), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                SendStatus.Failed -> Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_alert), null, tint = cs.error, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.chat_send_failed), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = cs.error)
                    Spacer(Modifier.width(4.dp))
                    CcButton(stringResource(R.string.action_retry), onClick = onRetry, kind = CcButtonKind.Tonal, icon = R.drawable.ic_refresh, height = 32.dp, horizontalPadding = 10.dp)
                }
            }
        }
    }
}

/** Zone de saisie du chat et de « Ajouter à la liste » : capsule surfaceVariant 52 dp + bouton envoyer rond primary 52 dp. */
@Composable
fun MessageInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    placeholder: String,
    sendDescription: String,
    modifier: Modifier = Modifier,
    @androidx.annotation.DrawableRes leadingIcon: Int? = null,
) {
    val cs = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.weight(1f).height(52.dp).background(cs.surfaceVariant, FullShape).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                Icon(painterResource(leadingIcon), null, tint = cs.onSurfaceVariant, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
            }
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = cs.onSurfaceVariant)
                BasicTextField(
                    value = value, onValueChange = onValueChange, singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onBackground),
                    cursorBrush = SolidColor(cs.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        CcIconButton(R.drawable.ic_send, sendDescription, onClick = onSend, tint = cs.onPrimary, containerColor = cs.primary, size = 52.dp, iconSize = 22.dp, enabled = value.isNotBlank())
    }
}
