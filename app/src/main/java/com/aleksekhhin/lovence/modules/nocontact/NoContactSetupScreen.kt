package com.aleksekhhin.lovence.modules.nocontact

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.androidx.compose.koinViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 07.1 / 07.2 No Contact · set up: start date (calendar + quick picks) → the contact rule (multi-select). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoContactSetupScreen(vm: NoContactViewModel = koinViewModel()) {
    val existing by vm.state.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val todayDate = LocalDate.now()
    var step by rememberSaveable { mutableIntStateOf(if (existing?.isSetUp == true) 2 else 1) }
    var month by rememberSaveable { mutableStateOf(YearMonth.from(todayDate).toString()) }
    var picked by rememberSaveable { mutableStateOf(todayDate.toString()) }
    val rule = rememberSaveable { mutableStateOf(setOf(0, 1, 2)) }
    LaunchedEffect(existing?.rule) { existing?.rule?.let { rule.value = it } }
    val ym = YearMonth.parse(month)
    val pickedDate = LocalDate.parse(picked)
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(44.dp).clip(CircleShape).then(if (step == 2) Modifier.clickableWithHaptics { step = 1 } else Modifier), contentAlignment = Alignment.Center) {
                    if (step == 2) Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back), tint = c.text, modifier = Modifier.size(22.dp))
                }
                Track(step / 2f, Modifier.weight(1f).padding(horizontal = 4.dp))
                Text(stringResource(R.string.common_n_of_m, step, 2), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(end = 8.dp))
            }
            AnimatedContent(step, transitionSpec = {
                if (targetState > initialState) slideInHorizontally(AppMotion.standard()) { it / 4 } + fadeIn(AppMotion.standard()) togetherWith slideOutHorizontally(AppMotion.standard()) { -it / 4 } + fadeOut(AppMotion.standard())
                else slideInHorizontally(AppMotion.standard()) { -it / 4 } + fadeIn(AppMotion.standard()) togetherWith slideOutHorizontally(AppMotion.standard()) { it / 4 } + fadeOut(AppMotion.standard())
            }, label = "setup") { s ->
                Column(Modifier.padding(horizontal = AppSpacing.md).padding(top = AppSpacing.xs), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (s == 1) {
                        PageHeader(stringResource(R.string.ncs_when_h1), stringResource(R.string.ncs_when_lede))
                        SurfaceCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(Icons.Default.ChevronLeft to R.string.ncs_prev_month to -1L, Icons.Default.ChevronRight to R.string.ncs_next_month to 1L).forEach { (pair, delta) ->
                                            Box(Modifier.size(36.dp).background(c.surface, CircleShape).border(1.dp, c.divider, CircleShape).clip(CircleShape).clickableWithHaptics { month = ym.plusMonths(delta).toString() }, contentAlignment = Alignment.Center) { Icon(pair.first, stringResource(pair.second), tint = c.text, modifier = Modifier.size(18.dp)) }
                                        }
                                    }
                                }
                                Calendar(month = ym, today = todayDate, picked = pickedDate, onPick = { picked = it.toString() })
                            }
                        }
                        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(R.string.ncs_today to 0, R.string.ncs_yesterday to 1, R.string.ncs_week_ago to 7, R.string.ncs_month_ago to 30, R.string.ncs_dont_remember to -1).forEach { (res, q) ->
                                Tag(stringResource(res), onClick = { val d = if (q < 0) todayDate else todayDate.minusDays(q.toLong()); picked = d.toString(); month = YearMonth.from(d).toString() })
                            }
                        }
                    } else {
                        PageHeader(stringResource(R.string.ncs_rule_h1), stringResource(R.string.ncs_rule_lede))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(R.string.rule_messages to null, R.string.rule_calls to null, R.string.rule_meeting to null, R.string.rule_reacting to null, R.string.rule_profile to R.string.rule_profile_hint).forEachIndexed { i, (res, hint) ->
                                OptionRow(stringResource(res), i in rule.value, { rule.value = if (i in rule.value) rule.value - i else rule.value + i }, hint = hint?.let { stringResource(it) }, multi = true)
                            }
                        }
                        Text(stringResource(R.string.ncs_rule_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    DockSpacer(1)
                }
            }
        }
        BottomDock { AppButton(stringResource(if (step == 1) R.string.common_continue else if (existing?.isSetUp == true) R.string.common_save else R.string.ncs_start_counting), { if (step == 1) step = 2 else if (existing?.isSetUp == true) vm.setRule(rule.value) else vm.setUp(pickedDate.toEpochDay(), rule.value) }) }
    }
}

/** `.cal`: Mon-first grid of a real month; past days pickable, today ringed, future dimmed. */
@Composable
private fun Calendar(month: YearMonth, today: LocalDate, picked: LocalDate, onPick: (LocalDate) -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val first = month.atDay(1)
    val lead = (first.dayOfWeek.value + 6) % 7                       // Monday = 0
    val cells: List<LocalDate> = (0 until lead).map { first.minusDays((lead - it).toLong()) } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    val padded = cells + (0 until (7 - cells.size % 7) % 7).map { month.atEndOfMonth().plusDays((it + 1).toLong()) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth()) { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { Text(it, style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)) } }
        padded.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { d ->
                    val dim = YearMonth.from(d) != month
                    val after = d.isAfter(today)
                    val sel = d == picked
                    val isToday = d == today
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).background(if (sel) c.tint else androidx.compose.ui.graphics.Color.Transparent, AppShapes.paper)
                            .border(if (sel || isToday) 1.5.dp else 0.dp, if (sel) c.accent else if (isToday) c.divider else androidx.compose.ui.graphics.Color.Transparent, AppShapes.paper)
                            .clip(AppShapes.paper).then(if (!dim && !after) Modifier.clickableWithHaptics { onPick(d) } else Modifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(d.dayOfMonth.toString(), style = t.subhead.copy(fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium), color = if (sel) c.accentText else if (after) c.divider else if (dim) c.textMuted.copy(alpha = .5f) else c.text)
                    }
                }
            }
        }
    }
}
