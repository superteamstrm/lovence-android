package com.aleksekhhin.lovence.modules.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.profile.FeelingNow
import com.aleksekhhin.lovence.domain.profile.Goal
import com.aleksekhhin.lovence.domain.profile.HardEvening
import com.aleksekhhin.lovence.domain.profile.HardestTime
import com.aleksekhhin.lovence.domain.profile.OnboardingResult
import com.aleksekhhin.lovence.domain.profile.TimeSince
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.androidx.compose.koinViewModel

/** Onboarding (prototype OnboardingAll.html, R-06): six questions, single-selects advance on tap, then the stage result (Result.html). */
@Composable
fun OnboardingScreen(vm: OnboardingViewModel = koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val step by vm.step.collectAsStateWithLifecycle()
    val a by vm.draft.collectAsStateWithLifecycle()
    val canContinue = when (step) { 1 -> a.hardEvenings.isNotEmpty(); 2 -> a.goal != null; 4 -> a.contactRule.isNotEmpty(); 5 -> a.hardestTime != null; else -> true }
    val rules = listOf(R.string.rule_messages, R.string.rule_calls, R.string.rule_meeting, R.string.rule_reacting, R.string.rule_profile).map { stringResource(it) }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics(onClick = vm::back), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back), tint = c.text, modifier = Modifier.size(22.dp)) }
                Track((step + 1) / 7f, Modifier.weight(1f).padding(horizontal = 4.dp))
                Text(stringResource(R.string.common_n_of_m, minOf(step + 1, 6), 6), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(end = 8.dp))
            }
            AnimatedContent(step, transitionSpec = { (slideInHorizontally(androidx.compose.animation.core.tween(AppMotion.STANDARD)) { it / 6 } + fadeIn(androidx.compose.animation.core.tween(AppMotion.STANDARD))) togetherWith (slideOutHorizontally(androidx.compose.animation.core.tween(AppMotion.FAST)) { -it / 6 } + fadeOut(androidx.compose.animation.core.tween(AppMotion.FAST))) }, label = "onboarding") { s ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (s) {
                        0 -> { Eyebrow(stringResource(R.string.ob_eyebrow_feeling), accent = true); PageHeader(stringResource(R.string.ob_feeling_title), stringResource(R.string.ob_feeling_line))
                            FeelingNow.entries.forEach { f -> OptionRow(stringResource(f.titleRes), a.feeling == f, { vm.pickFeeling(f) }) } }
                        1 -> { Eyebrow(stringResource(R.string.ob_eyebrow_loop), accent = true); PageHeader(stringResource(R.string.ob_loop_title), stringResource(R.string.ob_loop_line))
                            HardEvening.entries.forEach { e -> OptionRow(stringResource(e.titleRes), e in a.hardEvenings, { vm.toggleEvening(e) }, multi = true) } }
                        2 -> { Eyebrow(stringResource(R.string.ob_eyebrow_goal), accent = true); PageHeader(stringResource(R.string.ob_goal_title), stringResource(R.string.ob_goal_line))
                            Goal.entries.forEach { g -> OptionRow(stringResource(g.titleRes), a.goal == g, { vm.pickGoal(g) }, hint = stringResource(g.detailRes)) } }
                        3 -> { Eyebrow(stringResource(R.string.ob_eyebrow_time), accent = true); PageHeader(stringResource(R.string.ob_time_title), stringResource(R.string.ob_time_line))
                            TimeSince.entries.forEach { ts -> OptionRow(stringResource(ts.titleRes), a.timeSince == ts, { vm.pickTime(ts) }) } }
                        4 -> { Eyebrow(stringResource(R.string.ob_eyebrow_nocontact), accent = true); PageHeader(stringResource(R.string.ob_rule_title), stringResource(R.string.ob_rule_line))
                            rules.forEachIndexed { i, r -> OptionRow(r, i in a.contactRule, { vm.toggleRule(i) }, multi = true) } }
                        5 -> { Eyebrow(stringResource(R.string.ob_eyebrow_quiet), accent = true); PageHeader(stringResource(R.string.ob_hardest_title), stringResource(R.string.ob_hardest_line))
                            HardestTime.entries.forEach { h -> OptionRow(stringResource(h.titleRes), a.hardestTime == h, { vm.pickHardest(h) }) } }
                        else -> {
                            val r = OnboardingResult.from(a)
                            Eyebrow(stringResource(R.string.ob_result_from_answers), accent = true)
                            PageHeader(stringResource(R.string.ob_result_title, stringResource(r.stage.nameRes)), stringResource(R.string.ob_result_stage_of, stringResource(r.stage.nameRes), r.stage.ordinal + 1, 5))
                            SurfaceCard(kind = SurfaceKind.Sage) { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Eyebrow(stringResource(R.string.ob_result_looks_like), accent = true)
                                r.observations.forEach { Text("• " + stringResource(it), style = t.callout, color = c.text2) }
                            } }
                            SurfaceCard(kind = SurfaceKind.Blush) { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Eyebrow(stringResource(R.string.ob_result_tonight), accent = true); Text(stringResource(R.string.ob_result_minutes, r.taskMinutes), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted) }
                                Text(stringResource(r.taskRes), style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                                Text(stringResource(R.string.ob_result_tonight_line), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                            } }
                            Text(stringResource(R.string.ob_result_not_therapy), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                        }
                    }
                    if (s in 0..5) Image(
                        painterResource(GROW_FRAMES[s]), null,
                        Modifier.fillMaxWidth().height(96.dp).padding(top = 4.dp),
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.CenterStart,
                    )
                    DockSpacer(if (s == 6) 2 else 1)
                }
            }
        }
        BottomDock {
            when (step) {
                0, 3 -> Unit   // single-selects advance on tap
                6 -> { AppButton(stringResource(R.string.ob_result_start), { vm.finish(true) }); AppButton(stringResource(R.string.ob_result_skip), { vm.finish(false) }, variant = ButtonVariant.Quiet) }
                else -> AppButton(stringResource(if (step == 5) R.string.ob_see_result else R.string.ob_continue), vm::advance, state = if (canContinue) ButtonState.Default else ButtonState.Waiting)
            }
        }
    }
}

/** The branch gains a leaf per question and opens a blossom on the last one (prototype Onboarding.html). */
private val GROW_FRAMES = intArrayOf(R.drawable.grow_1, R.drawable.grow_2, R.drawable.grow_3, R.drawable.grow_4, R.drawable.grow_5, R.drawable.grow_6)
