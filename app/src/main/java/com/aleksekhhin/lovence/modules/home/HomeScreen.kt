package com.aleksekhhin.lovence.modules.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.CourseCard
import com.aleksekhhin.lovence.ui.components.Mood
import com.aleksekhhin.lovence.ui.components.MoodSection
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SupportRow
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.components.TaskRow
import com.aleksekhhin.lovence.ui.components.TaskState
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

/** 01 Home (v2, option B): greeting, mood → chip, sage "Tonight" dashboard, one course, support rows, Explore group. Sample data until Part 3 logic. */
@Composable
fun HomeScreen(nav: NavigationManager = koinInject(), tabs: com.aleksekhhin.lovence.modules.shell.TabsViewModel = org.koin.androidx.compose.koinViewModel(), programsVm: com.aleksekhhin.lovence.modules.programs.ProgramsViewModel = org.koin.androidx.compose.koinViewModel(), profile: com.aleksekhhin.lovence.domain.profile.ProfileRepository = koinInject()) {
    val answers by profile.answers.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val mood by tabs.mood.collectAsStateWithLifecycle()
    val nc by tabs.noContact.collectAsStateWithLifecycle()
    val programs by programsVm.progress.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
        Spacer(Modifier.height(0.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.home_greeting, "Sofia"), style = t.displayM, color = c.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(stringResource(R.string.home_sub), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(buildString { }, style = t.footnote, color = c.textMuted)
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.home_stage, stringResource(answers.stage.nameRes)), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                    Text(" · " + stringResource(R.string.home_programs_active, programs?.count { it.status == com.aleksekhhin.lovence.domain.programs.ProgramStatus.Active } ?: 0), style = t.footnote, color = c.textMuted)
                }
                TextLink(stringResource(R.string.home_roadmap_link), { nav.navigate(Route.Roadmap) }, small = true)
            }
        }
        PortraitBanner { nav.navigate(Route.Portrait) }
        MoodSection(mood, tabs::setMood)
        SurfaceCard(kind = SurfaceKind.Sage, padding = false) {
            Box {
                Image(painterResource(R.drawable.home_tonight_leaf), null, Modifier.align(Alignment.BottomEnd).width(83.sdp).alpha(0.5f))
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.home_tonight), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                        TextLink(stringResource(R.string.home_all_programs), { nav.navigate(Route.Programs) }, small = true)
                    }
                    Column {
                        val list = (programs ?: emptyList()).filter { !it.program.exploreOnly }
                        if (list.isEmpty()) Text(stringResource(R.string.home_no_programs), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted, modifier = Modifier.padding(top = 4.dp))
                        list.forEachIndexed { i, p ->
                            val course = p.program.kind == com.aleksekhhin.lovence.domain.programs.ProgramKind.Course
                            val paused = p.status == com.aleksekhhin.lovence.domain.programs.ProgramStatus.Paused
                            val head = p.program.name + " · " + (if (course) stringResource(R.string.programs_steps_done, p.doneCount, p.program.units.size) else stringResource(R.string.programs_day_of, p.currentUnit, p.program.units.size))
                            TaskRow(
                                head,
                                if (paused) stringResource(R.string.home_paused_task) else p.unit.title,
                                when { paused -> stringResource(R.string.programs_no_rush); p.todayDone -> stringResource(R.string.home_done_today); else -> p.unit.eyebrow ?: stringResource(R.string.program_tonight) },
                                when { paused -> TaskState.Paused; p.todayDone -> TaskState.Done; else -> TaskState.Todo },
                                { nav.navigate(if (course) Route.Course(p.program.id) else Route.ProgramDay(p.program.id)) }, first = i == 0,
                            )
                        }
                    }
                }
            }
        }
        Column {
            SectionHeader(stringResource(R.string.home_space_for_you), stringResource(R.string.common_see_more), { nav.navigate(Route.CoursesList(com.aleksekhhin.lovence.modules.courses.CoursesKind.All.name)) })
            // The first recommended course from the catalog (iOS: Easing Stress & Anxiety leads the recommended list).
            com.aleksekhhin.lovence.domain.programs.ProgramCatalog.courses.firstOrNull()?.let { course -> CourseCard(course.name, course.caption, course.cover ?: R.drawable.cover_rebuilding, { nav.navigate(Route.Course(course.id)) }) }
        }
        Column {
            SectionHeader(stringResource(R.string.home_here_when))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SupportRow(stringResource(R.string.tool_text_your_ex), stringResource(R.string.tool_text_your_ex_sub), R.drawable.fig_text_your_ex, nav::restartSos, blush = true)
                SupportRow(stringResource(R.string.tool_no_contact), nc?.takeIf { it.isSetUp }?.let { stringResource(R.string.tool_no_contact_sub_counted, it.freeLast30) } ?: stringResource(R.string.tool_no_contact_sub), R.drawable.fig_no_contact, { nav.navigate(Route.NoContact) })
                SupportRow(stringResource(R.string.tool_journal), stringResource(R.string.tool_journal_sub), R.drawable.fig_thought_journal, { nav.navigate(Route.ThoughtJournal) })
                SupportRow(stringResource(R.string.tool_breathe), stringResource(R.string.tool_breathe_sub), R.drawable.fig_breathe, { nav.navigate(Route.Breathe) })
            }
            Box(Modifier.fillMaxWidth().padding(top = 16.dp).height(AppSpacing.hairline).background(c.divider))
            Text(stringResource(R.string.explore_optional), style = t.footnote.copy(fontWeight = FontWeight.SemiBold, letterSpacing = androidx.compose.ui.unit.TextUnit(0.3f, androidx.compose.ui.unit.TextUnitType.Sp)), color = c.accentText, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SupportRow(stringResource(R.string.tool_findwords), stringResource(R.string.tool_findwords_sub), R.drawable.fig_find_the_words, { nav.navigate(Route.FindWords) })
            }
        }
        Tail(stringResource(R.string.home_tail)) { Image(painterResource(R.drawable.sprig_olive_small), null, Modifier.size(40.dp, 31.dp).alpha(0.9f)) }
        Spacer(Modifier.height(AppSpacing.lg))
    }
}

/**
 * Home's promo for Portrait of Your Future Love (iOS `RDPortraitBanner`, MT-113): what you get and
 * one button at the start, the two pencil portraits at the end. The whole card is the button — the
 * pill is its label, so the touch target is the card, not a 24 dp capsule. The row it replaces in
 * "More · Optional" is gone from Home so the tool is not listed twice; Explore keeps its own.
 */
@Composable
private fun PortraitBanner(onClick: () -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Row(
        Modifier.fillMaxWidth().clip(com.aleksekhhin.lovence.ui.theme.AppShapes.lg)
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(c.tint, c.tint2)))
            .border(AppSpacing.hairline, c.tintStrong, com.aleksekhhin.lovence.ui.theme.AppShapes.lg)
            .clickableWithHaptics(onClick = onClick)
            .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.home_portrait_tag), style = t.caption.copy(fontWeight = FontWeight.SemiBold), color = c.accentText)
            Text(stringResource(R.string.tool_portrait), style = t.headline, color = c.text)
            Text(stringResource(R.string.home_portrait_sub), style = t.footnote.copy(fontWeight = FontWeight.Normal), color = c.text2)
            Box(Modifier.padding(top = 6.dp).clip(com.aleksekhhin.lovence.ui.theme.AppShapes.pill).background(c.accent).padding(horizontal = 14.dp, vertical = 7.dp)) {
                Text(stringResource(R.string.home_portrait_cta), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.onAccent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Image(painterResource(R.drawable.portrait_banner), null, Modifier.size(88.sdp))
    }
}
