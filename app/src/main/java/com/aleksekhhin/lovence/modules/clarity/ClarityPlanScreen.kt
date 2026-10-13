package com.aleksekhhin.lovence.modules.clarity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.StepRow
import com.aleksekhhin.lovence.ui.components.StepState
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

/** 32.3 Clarity plan — three phases, the "one message on day 12" rule up front, day list. */
@Composable
fun ClarityPlanScreen(nav: NavigationManager = koinInject(), progress: com.aleksekhhin.lovence.domain.clarity.ClarityProgress = koinInject()) {
    val cs by progress.state.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar(stringResource(R.string.clarity_title), NavLeading.Back, nav::goBack)
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                PageHeader(stringResource(R.string.cp_h1), stringResource(R.string.cp_lede))
                SurfaceCard(kind = SurfaceKind.Sage) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        androidx.compose.foundation.layout.FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(R.string.cp_how_it_works), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                            Text(stringResource(R.string.cp_day12_rule), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                        }
                        val heads = androidx.compose.ui.res.stringArrayResource(R.array.cp_phase_heads)
                        val bodies = androidx.compose.ui.res.stringArrayResource(R.array.cp_phase_bodies)
                        listOf("①", "②", "③").forEachIndexed { i, n ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(n, style = t.subhead, color = c.sageText, modifier = Modifier.padding(top = 2.dp))
                                Text(buildAnnotatedString { withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = c.text)) { append(heads[i]) }; append(" " + bodies[i]) }, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.text2)
                            }
                        }
                    }
                }
                Column {
                    SectionHeader(stringResource(R.string.cp_the_14_days))
                    SurfaceCard {
                        com.aleksekhhin.lovence.domain.clarity.ClarityContent.days.forEachIndexed { i, d ->
                            val st = when { d.index in cs.doneDays -> StepState.Done; d.index == cs.currentDay -> StepState.Now; else -> StepState.Locked }
                            StepRow(d.index, stringResource(d.title), st, if (st != StepState.Locked) ({ nav.navigate(Route.ClarityDay(d.index)) }) else null, subtitle = d.subtitle?.let { stringResource(it) }, duration = stringResource(R.string.cat_minutes, d.minutes), first = i == 0)
                        }
                    }
                }
                Text(stringResource(R.string.cp_scope), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                DockSpacer(2)
            }
        }
        BottomDock {
            AppButton(if (cs.isFinished) stringResource(R.string.cp_finished) else if (cs.doneDays.isEmpty()) stringResource(R.string.cp_start_day1) else stringResource(R.string.cp_continue_day, cs.currentDay), { if (!cs.isFinished) nav.navigate(Route.ClarityDay(cs.currentDay)) else nav.goBack() })
            AppButton(stringResource(R.string.pt_not_now), nav::goBack, variant = ButtonVariant.Quiet)
        }
    }
}
