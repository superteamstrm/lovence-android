package com.aleksekhhin.lovence.modules.nocontact

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.nocontact.DayKind
import com.aleksekhhin.lovence.domain.nocontact.NoContactState
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SectionTitle
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 07 No Contact — real cumulative count; before set-up it shows the 12b "start" state. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoContactScreen(vm: NoContactViewModel = koinViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val st = s ?: return Box(Modifier.fillMaxSize().background(c.bg))
    val ruleNames = stringArrayResource(R.array.contact_rule_names)
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            NavBar(stringResource(R.string.nocontact_title), NavLeading.Back, vm::back) { if (st.isSetUp) TextLink(stringResource(R.string.milestones_title), vm::openMilestones, small = true) }
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                PageHeader(stringResource(if (st.isSetUp) R.string.nocontact_h1 else R.string.nocontact_start_h1), stringResource(if (st.isSetUp) R.string.nocontact_lede else R.string.nocontact_start_lede))
                SurfaceCard(kind = SurfaceKind.Sage) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(st.freeLast30.toString(), style = t.displayXL.copy(fontSize = 49.ssp, lineHeight = 52.ssp), color = c.text)
                                Text(stringResource(R.string.nocontact_of_last_30), style = t.headline, color = c.textMuted, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp))
                            }
                            Text(
                                if (st.isSetUp) stringResource(R.string.nocontact_counter_sub, st.longestRun, LocalDate.ofEpochDay(st.startDay!!).format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)))
                                else stringResource(R.string.nocontact_start_counter_sub),
                                style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted,
                            )
                        }
                        DotCalendar(st.last30)
                        if (st.isSetUp) Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            LegendDot(DayKind.Free, stringResource(R.string.nocontact_legend_free)); LegendDot(DayKind.Urge, stringResource(R.string.nocontact_legend_urge)); LegendDot(DayKind.Contact, stringResource(R.string.nocontact_legend_contact))
                        }
                    }
                }
                if (st.isSetUp) {
                    val next = st.nextMilestone
                    if (next != null) SurfaceCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.nocontact_next, next.days), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                                Text(stringResource(R.string.nocontact_to_go, st.toNext), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                            }
                            Track(st.freeTotal / next.days.toFloat())
                            Text(stringResource(R.string.nocontact_next_body, stringArrayResource(R.array.milestone_names)[next.tier - 1]), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle(stringResource(R.string.nocontact_something_happened))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppButton(stringResource(R.string.nocontact_had_urge), vm::hadUrge, Modifier.weight(1f), ButtonVariant.Secondary, height = 52.dp)
                            AppButton(stringResource(R.string.nocontact_had_contact), vm::hadContact, Modifier.weight(1f), ButtonVariant.Secondary, height = 52.dp)
                        }
                        Text(stringResource(R.string.nocontact_log_note), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(stringResource(R.string.nocontact_what_counts), stringResource(R.string.common_edit), vm::openSetup)
                        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ruleNames.forEachIndexed { i, n -> Tag(n, strike = i !in st.rule) }
                        }
                        if (4 !in st.rule) Text(stringResource(R.string.nocontact_rule_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            SectionTitle(stringResource(R.string.nocontact_what_counts)); Text(stringResource(R.string.nocontact_from_onboarding), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ruleNames.forEachIndexed { i, n -> if (i != 3) OptionRow(n, i in st.rule, { }, hint = if (i == 4) stringResource(R.string.nocontact_profile_hint) else null, multi = true) }
                        }
                    }
                    DockSpacer(1)
                }
            }
        }
        if (!st.isSetUp) BottomDock { AppButton(stringResource(R.string.nocontact_start_tonight), vm::openSetup) }
    }
}

/** `.dots`: last 30 days, 10 per row; filled = contact-free, dashed = urge held, outlined = contact / not counted; today ringed. */
@Composable
fun DotCalendar(days: List<DayKind>, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        days.chunked(10).forEachIndexed { r, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEachIndexed { i, d ->
                    val today = r * 10 + i == days.lastIndex
                    Box(Modifier.weight(1f).aspectRatio(1f).then(if (today) Modifier.border(2.dp, c.accent, CircleShape).padding(3.dp) else Modifier)) { Dot(d, Modifier.fillMaxSize()) }
                }
            }
        }
    }
}

@Composable
private fun Dot(d: DayKind, modifier: Modifier) {
    val c = LovenceTheme.colors
    when (d) {
        DayKind.Free -> Box(modifier.background(c.accentWarm, CircleShape))
        DayKind.Contact, DayKind.NotCounted -> Box(modifier.background(c.surface, CircleShape).border(1.dp, c.divider, CircleShape))
        DayKind.Urge -> { val col = c.accentWarm; Box(modifier.background(c.surface, CircleShape).drawBehind { drawCircle(col, radius = size.minDimension / 2 - 1.dp.toPx(), style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f)))) }) }
    }
}

@Composable
private fun LegendDot(d: DayKind, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Dot(d, Modifier.size(10.dp))
        Text(label, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.Medium), color = LovenceTheme.colors.textMuted)
    }
}
