package com.aleksekhhin.lovence.modules.sos.views

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.AppSheet
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.ListRow
import com.aleksekhhin.lovence.ui.components.RowTone
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** Visible on every SOS screen; never gated. US lines in Part 1, per-storefront routing comes with Safety (Part 7). */
@Composable
fun TalkToHumanSheet(onDismiss: () -> Unit, onSafety: () -> Unit, onLeave: () -> Unit) {
    val ctx = LocalContext.current
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    fun open(uri: String) { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri))) } }
    AppSheet(stringResource(R.string.human_title), onDismiss) {
        Text(stringResource(R.string.human_lede), style = t.body, color = c.textMuted)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ListRow(stringResource(R.string.human_988), { open("tel:988") }, subtitle = stringResource(R.string.human_988_sub), icon = Icons.Default.Phone, tone = RowTone.Sos)
            ListRow(stringResource(R.string.human_text), { open("sms:741741?body=HOME") }, subtitle = stringResource(R.string.human_text_sub), icon = Icons.Default.ChatBubbleOutline)
            ListRow(stringResource(R.string.human_local), onSafety, subtitle = stringResource(R.string.human_local_sub), icon = Icons.Default.Public)
            ListRow(stringResource(R.string.human_friend), onSafety, subtitle = stringResource(R.string.human_friend_sub), icon = Icons.Default.Favorite)
        }
        Text(stringResource(R.string.human_footnote), style = t.footnote, color = c.textMuted)
        AppButton(stringResource(R.string.common_leave_quietly), onLeave, variant = ButtonVariant.Quiet, icon = Icons.Default.VisibilityOff)
    }
}
