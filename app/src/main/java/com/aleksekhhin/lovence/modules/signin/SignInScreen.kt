package com.aleksekhhin.lovence.modules.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.PaperTextField
import com.aleksekhhin.lovence.ui.components.asValueAtEnd
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.androidx.compose.koinViewModel

/** Email sign-in (iOS RDSignInEmailView / RDSignInCodeView): address, six-digit code, result. */
@Composable
fun SignInScreen(vm: SignInViewModel = koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val s by vm.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize()) {
            NavBar(stringResource(R.string.si_nav), NavLeading.Back, vm::back)
            Column(
                Modifier.fillMaxSize().padding(horizontal = AppSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.section),
            ) {
                when (s.step) {
                    SignInStep.Email -> {
                        PageHeader(stringResource(R.string.si_title), stringResource(R.string.si_note))
                        PaperTextField(
                            value = s.email.asValueAtEnd(),
                            onValueChange = { v: TextFieldValue -> vm.email(v.text) },
                            label = stringResource(R.string.si_email_hint),
                            placeholder = stringResource(R.string.si_email_hint),
                            minLines = 1, maxLines = 1,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        )
                    }
                    SignInStep.Code -> {
                        PageHeader(stringResource(R.string.si_code_title), stringResource(R.string.si_code_sub, s.email))
                        PaperTextField(
                            value = s.code.asValueAtEnd(),
                            onValueChange = { v: TextFieldValue -> vm.code(v.text) },
                            label = stringResource(R.string.si_code_title),
                            placeholder = "000000",
                            minLines = 1, maxLines = 1,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        )
                        Text(stringResource(R.string.si_code_hint), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    SignInStep.Done -> PageHeader(
                        stringResource(if (s.foundPlan) R.string.si_found else R.string.si_no_plan_h),
                        stringResource(if (s.foundPlan) R.string.si_found_line else R.string.si_no_plan_line),
                    )
                }
                when (s.alert) {
                    SignInAlert.BadCode -> R.string.si_err_code
                    SignInAlert.TooManyAttempts -> R.string.si_err_attempts
                    SignInAlert.NoPlan -> R.string.si_no_plan_line
                    SignInAlert.Network -> R.string.si_err_network
                    SignInAlert.None -> null
                }?.let { Text(stringResource(it), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.accentText) }
                DockSpacer(2)
            }
        }
        BottomDock {
            when (s.step) {
                SignInStep.Email -> AppButton(
                    stringResource(R.string.common_continue), vm::send,
                    state = if (s.busy) ButtonState.Waiting else if (vm.canSend) ButtonState.Default else ButtonState.Waiting,
                )
                SignInStep.Code -> {
                    AppButton(
                        stringResource(R.string.si_verify), vm::verify,
                        state = if (s.busy || !vm.canVerify) ButtonState.Waiting else ButtonState.Default,
                    )
                    AppButton(
                        if (s.resendIn > 0) stringResource(R.string.si_resend_in, s.resendIn) else stringResource(R.string.si_resend),
                        vm::resend, variant = ButtonVariant.Quiet,
                        state = if (s.resendIn > 0) ButtonState.Waiting else ButtonState.Default,
                    )
                }
                SignInStep.Done -> AppButton(stringResource(R.string.common_done), vm::close)
            }
        }
    }
}
