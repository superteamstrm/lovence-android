package com.aleksekhhin.lovence.modules.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.CourseTile
import com.aleksekhhin.lovence.ui.components.ProgramCard
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SupportRow
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.compose.koinInject

/** 02 Explore: programs strip, tools, courses 2-up by theme, goal-filtered optional group. Sample data. */
@Composable
fun ExploreScreen(nav: NavigationManager = koinInject(), tabs: com.aleksekhhin.lovence.modules.shell.TabsViewModel = org.koin.androidx.compose.koinViewModel(), programsVm: com.aleksekhhin.lovence.modules.programs.ProgramsViewModel = org.koin.androidx.compose.koinViewModel(), profile: com.aleksekhhin.lovence.domain.profile.ProfileRepository = koinInject(), clarity: com.aleksekhhin.lovence.domain.clarity.ClarityProgress = koinInject()) {
    val answers by profile.answers.collectAsStateWithLifecycle()
    val clarityState by clarity.state.collectAsStateWithLifecycle()
    val showsClarity = answers.showsClarity || clarityState.doneDays.isNotEmpty()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val nc by tabs.noContact.collectAsStateWithLifecycle()
    val programs by programsVm.progress.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
        Spacer(Modifier.height(0.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.tab_explore), style = t.displayM, color = c.text)
                Text(stringResource(R.string.explore_sub), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.explore_goal_prefix), style = t.footnote, color = c.textMuted)
                Text(" " + stringResource((answers.goal ?: com.aleksekhhin.lovence.domain.profile.Goal.unsure).shortRes) + " · ", style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                TextLink(stringResource(R.string.common_change), { nav.navigate(Route.GoalEdit) }, small = true)
            }
        }
        Column {
            SectionHeader(stringResource(R.string.explore_your_programs), stringResource(R.string.home_all_programs), { nav.navigate(Route.Programs) })
            val list = programs ?: emptyList()
            if (list.isEmpty()) Text(stringResource(R.string.explore_no_programs), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
            else Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                list.forEach { p ->
                    val course = p.program.kind == com.aleksekhhin.lovence.domain.programs.ProgramKind.Course
                    val paused = p.status == com.aleksekhhin.lovence.domain.programs.ProgramStatus.Paused
                    ProgramCard(p.program.name, stringResource(if (paused) R.string.programs_paused else R.string.program_active), p.fraction,
                        if (course) stringResource(R.string.programs_steps_done, p.doneCount, p.program.units.size) else stringResource(R.string.programs_day_of, p.currentUnit, p.program.units.size),
                        stringResource(if (p.todayDone) R.string.program_done_today else if (course) R.string.programs_next_step else R.string.program_tonight),
                        { nav.navigate(if (course) Route.Course(p.program.id) else Route.ProgramDay(p.program.id)) })
                }
            }
        }
        Column {
            SectionHeader(stringResource(R.string.explore_tools))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SupportRow(stringResource(R.string.tool_text_your_ex), stringResource(R.string.tool_text_your_ex_sub), R.drawable.fig_text_your_ex, nav::restartSos, blush = true)
                SupportRow(stringResource(R.string.tool_no_contact), nc?.takeIf { it.isSetUp }?.let { stringResource(R.string.tool_no_contact_sub_counted, it.freeLast30) } ?: stringResource(R.string.tool_no_contact_sub), R.drawable.fig_no_contact, { nav.navigate(Route.NoContact) })
                SupportRow(stringResource(R.string.tool_journal), stringResource(R.string.tool_journal_sub), R.drawable.fig_thought_journal, { nav.navigate(Route.ThoughtJournal) })
                SupportRow(stringResource(R.string.tool_breathe), stringResource(R.string.tool_breathe_sub), R.drawable.fig_breathe, { nav.navigate(Route.Breathe) })
                SupportRow(stringResource(R.string.tool_roadmap), stringResource(R.string.tool_roadmap_sub), R.drawable.fig_roadmap, { nav.navigate(Route.Roadmap) })
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column {
                SectionHeader(stringResource(R.string.home_space_for_you), stringResource(R.string.common_see_all), { nav.navigate(Route.Programs) })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CourseTile("Thriving on Your Own", "5 gentle steps · 12 min", R.drawable.cover_thriving, { nav.navigate(Route.Course("thriving")) }, Modifier.weight(1f))
                    CourseTile("Rebuilding After a Breakup", "9 steps · 40 min", R.drawable.cover_rebuilding, { nav.navigate(Route.Course("rebuilding")) }, Modifier.weight(1f))
                }
            }
            Column {
                SectionHeader(stringResource(R.string.explore_mind_mood), stringResource(R.string.common_see_all), { nav.navigate(Route.Programs) })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CourseTile("Easing Stress & Anxiety", "5 steps · 18 min", R.drawable.cover_easing_stress, { nav.navigate(Route.Course("stress")) }, Modifier.weight(1f))
                    CourseTile("Better Sleep Habits", "3 steps · 10 min", R.drawable.cover_better_sleep, { nav.navigate(Route.Course("sleep")) }, Modifier.weight(1f))
                }
            }
        }
        Column {
            Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
            Text(stringResource(R.string.explore_optional), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.accentText, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SupportRow(stringResource(R.string.tool_portrait), stringResource(R.string.tool_portrait_sub_plus), R.drawable.fig_portrait, { nav.navigate(Route.ComingLater("portrait")) })
                SupportRow(stringResource(R.string.tool_findwords), stringResource(R.string.tool_findwords_sub), R.drawable.fig_find_the_words, { nav.navigate(Route.ComingLater("findwords")) })
                SupportRow(stringResource(R.string.tool_palm), stringResource(R.string.tool_palm_sub), R.drawable.fig_love_palm, { nav.navigate(Route.ComingLater("palm")) })
            }
            if (showsClarity) TextLink(stringResource(R.string.explore_open_clarity), { nav.navigate(if (clarityState.doneDays.isNotEmpty()) Route.ClarityPlan else Route.ClaritySafety) }, small = true)
            else Text(stringResource(R.string.explore_clarity_hidden), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(top = 10.dp))
        }
        Tail(stringResource(R.string.explore_tail))
        Spacer(Modifier.height(AppSpacing.lg))
    }
}
