package com.aleksekhhin.lovence.modules.clarity

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

/** 29 Clarity · safety gate — HARK-based screen; "none" unlocks, anything else swaps the dock to Talk to a human. Answer is never stored. */
@Composable
fun ClaritySafetyScreen(nav: NavigationManager = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val items = listOf(R.string.cs_i1, R.string.cs_i2, R.string.cs_i3, R.string.cs_i4, R.string.cs_i5, R.string.cs_i6, R.string.cs_unsure)
    val picked = rememberSaveable { mutableStateOf(setOf<Int>()) }
    val none = rememberSaveable { mutableStateOf(false) }
    val flagged = picked.value.isNotEmpty()
    val onlyUnsure = flagged && picked.value == setOf(6)
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar(stringResource(R.string.cs_title), NavLeading.Back, nav::goBack) { TextLink(stringResource(R.string.safety_quick_exit), { nav.navigate(Route.Breathe) }, small = true) }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Eyebrow(stringResource(R.string.cs_eyebrow), accent = true)
                    PageHeader(stringResource(R.string.cs_h1), stringResource(R.string.cs_lede))
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.cs_question), style = t.headline, color = c.text)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items.forEachIndexed { i, r -> OptionRow(stringResource(r), i in picked.value, { picked.value = if (i in picked.value) picked.value - i else picked.value + i; none.value = false }, multi = true) }
                        OptionRow(stringResource(R.string.cs_none), none.value, { none.value = !none.value; if (none.value) picked.value = emptySet() }, Modifier.padding(top = 8.dp), multi = true)
                    }
                }
                AnimatedVisibility(flagged) {
                    SurfaceCard(kind = SurfaceKind.Blush) {
                        Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(if (onlyUnsure) R.string.cs_warn_unsure else R.string.cs_warn_h), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                            Text(stringResource(R.string.cs_warn_body), style = t.callout, color = c.text2)
                            // The country's own line, not a hardcoded US number — the Safety screen already resolves this.
                            val country = com.aleksekhhin.lovence.domain.safety.SafetyLines.forDevice()
                            val line = country?.abuseLine
                            Text(
                                if (country != null && line != null) stringResource(R.string.cs_warn_lines, line.name, stringResource(line.detailRes), country.emergencyNumber)
                                else stringResource(R.string.cs_warn_lines_anywhere),
                                style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.text,
                            )
                        }
                    }
                }
                Text(stringResource(R.string.cs_scope), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                DockSpacer(1)
            }
        }
        BottomDock {
            if (flagged) AppButton(stringResource(R.string.human_title), { nav.navigate(Route.Safety) }, variant = ButtonVariant.Sos)
            else AppButton(stringResource(if (none.value) R.string.cs_continue else R.string.cs_answer_to_continue), { nav.navigate(Route.ClarityQuiz) }, state = if (none.value) ButtonState.Default else ButtonState.Waiting)
        }
    }
}
