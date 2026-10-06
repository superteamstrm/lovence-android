package com.aleksekhhin.lovence.modules.sos.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.AppSheet
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** Leaving SOS with a draft: reassurance, not a destructive confirm — the draft is already saved. */
@Composable
fun LeaveSheet(onDismiss: () -> Unit, onLeave: () -> Unit, onKeepWriting: () -> Unit) {
    AppSheet(stringResource(R.string.leave_title), onDismiss) {
        Text(stringResource(R.string.leave_body), style = LovenceTheme.type.body, color = LovenceTheme.colors.textMuted)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(stringResource(R.string.leave_leave), onLeave)
            AppButton(stringResource(R.string.leave_keep_writing), onKeepWriting, variant = ButtonVariant.Secondary)
        }
    }
}
