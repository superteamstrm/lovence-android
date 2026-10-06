package com.aleksekhhin.lovence.modules.sos.vault

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.modules.sos.SosFlowViewModel
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PaperTextField
import com.aleksekhhin.lovence.ui.components.asValueAtEnd
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import java.text.DateFormat
import java.util.Date

/** 23 SOS · Unsent — say it all here; autosaved draft, sentence starters, waiting CTA. */
@Composable
fun VaultScreen(flow: SosFlowViewModel) {
    val s by flow.state.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var value by remember { mutableStateOf(s.draft.asValueAtEnd()) }
    LaunchedEffect(s.draft) { if (s.draft != value.text) value = s.draft.asValueAtEnd() }   // Start fresh / starter taps
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }                                               // writing is the only task
    val empty = value.text.isBlank()
    val starters = stringArrayResource(R.array.sos_vault_starters)

    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar(stringResource(R.string.sos_vault_title), NavLeading.Back, flow::back)
            Column(Modifier.padding(horizontal = AppSpacing.md).padding(top = AppSpacing.xs), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.sos_vault_h1), style = t.displayL, color = c.text)
                Text(stringResource(R.string.sos_vault_lede), style = t.body, color = c.textMuted)
            }
            Column(Modifier.padding(horizontal = AppSpacing.md).padding(top = AppSpacing.md)) {
                AnimatedVisibility(s.restoredAt != null && !empty) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        val time = remember(s.restoredAt) { DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(s.restoredAt ?: 0)) }
                        Text(stringResource(R.string.sos_vault_restored, time), style = t.footnote, color = c.textMuted, modifier = Modifier.weight(1f))
                        AppButton(stringResource(R.string.sos_vault_start_fresh), flow::startFresh, variant = ButtonVariant.Tertiary, fullWidth = false)
                    }
                }
                PaperTextField(
                    value, { value = it; flow.setDraft(it.text) },
                    label = stringResource(R.string.sos_vault_field_label), placeholder = stringResource(R.string.sos_vault_placeholder), focusRequester = focus,
                )
                // Starters collapse (height + fade) once writing starts; the lock line below does not jump.
                AnimatedVisibility(
                    empty,
                    enter = expandVertically(tween(200, easing = AppMotion.ease)) + fadeIn(tween(150)),
                    exit = shrinkVertically(tween(200, easing = AppMotion.ease)) + fadeOut(tween(150)),
                ) {
                    Row(Modifier.padding(top = 10.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        starters.forEach { st ->
                            Box(Modifier.height(44.dp), contentAlignment = Alignment.Center) {
                                Box(
                                    Modifier.height(36.dp).background(c.surface, AppShapes.pill).border(1.dp, c.divider, AppShapes.pill).clip(AppShapes.pill)
                                        .clickableWithHaptics { flow.setDraft("$st ") }.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("$st…", style = t.subhead.copy(fontSize = 11.ssp, lineHeight = 15.ssp), color = c.text2, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Lock, null, tint = c.textMuted, modifier = Modifier.size(14.dp))
                    Text(stringResource(R.string.sos_vault_private), style = t.footnote, color = c.textMuted)
                }
            }
            DockSpacer(1)
        }
        BottomDock {
            AppButton(
                stringResource(if (empty) R.string.sos_vault_cta_waiting else R.string.sos_vault_cta), flow::keepLetter,
                state = if (empty) ButtonState.Waiting else ButtonState.Default,
            )
        }
    }
}
