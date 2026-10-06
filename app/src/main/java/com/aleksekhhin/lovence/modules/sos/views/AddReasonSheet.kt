package com.aleksekhhin.lovence.modules.sos.views

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.AppSheet
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.PaperTextField
import com.aleksekhhin.lovence.ui.components.asValueAtEnd
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** "Add a reason": Cancel · title · Save (waits for text), hint, a 3–6 line paper field. */
@Composable
fun AddReasonSheet(text: String, onText: (String) -> Unit, onCancel: () -> Unit, onSave: () -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var value by remember { mutableStateOf(text.asValueAtEnd()) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val can = value.text.isNotBlank()
    AppSheet(null, onCancel) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AppButton(stringResource(R.string.common_cancel), onCancel, variant = ButtonVariant.Tertiary, fullWidth = false)
            Text(stringResource(R.string.sos_reasons_add_title), style = t.headline, color = c.text, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            AppButton(stringResource(R.string.common_save), onSave, variant = ButtonVariant.Tertiary, fullWidth = false, state = if (can) ButtonState.Default else ButtonState.Waiting)
        }
        Text(stringResource(R.string.sos_reasons_add_hint), style = t.footnote, color = c.textMuted)
        PaperTextField(
            value, { value = it; onText(it.text) },
            label = stringResource(R.string.sos_reasons_add_label), placeholder = stringResource(R.string.sos_reasons_add_placeholder),
            minLines = 3, maxLines = 6, focusRequester = focus,
        )
        Spacer(Modifier.imePadding())
    }
}
