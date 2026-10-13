package com.aleksekhhin.lovence.modules.programs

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.programs.ProgramCatalog
import com.aleksekhhin.lovence.domain.programs.ProgramKind
import com.aleksekhhin.lovence.domain.programs.ProgramProgress
import com.aleksekhhin.lovence.domain.programs.ProgramStatus
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SectionTitle
import com.aleksekhhin.lovence.ui.components.SupportRow
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 13 Programs — active, paused, start a new one; 12c empty state when nothing runs. Real progress. */
@Composable
fun ProgramsScreen(vm: ProgramsViewModel = koinViewModel()) {
    val all by vm.progress.collectAsStateWithLifecycle()
    val answers by org.koin.compose.koinInject<com.aleksekhhin.lovence.domain.profile.ProfileRepository>().answers.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val list = all ?: return Box(Modifier.fillMaxSize().background(c.bg))
    val active = list.filter { it.status == ProgramStatus.Active }
    val paused = list.filter { it.status == ProgramStatus.Paused }
    val running = list.map { it.program.id }.toSet()
    val catalog = ProgramCatalog.all.filter { it.id !in running }
    val empty = list.isEmpty()
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            NavBar(stringResource(R.string.programs_title), NavLeading.Back, vm::back)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                PageHeader(stringResource(R.string.programs_h1), stringResource(if (empty) R.string.programs_lede_empty else R.string.programs_lede))
                if (empty) {
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(painterResource(R.drawable.empty_programs), null, Modifier.size(114.sdp))
                        Text(stringResource(R.string.programs_empty_sub), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                    }
                    Column {
                        SectionHeader(stringResource(R.string.programs_for_stage, stringResource(answers.stage.nameRes)))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SurfaceCard {
                                Column(Modifier.clickableWithHaptics(useDefaultIndication = false) { vm.start(ProgramCatalog.recovery.id); vm.open(ProgramCatalog.recovery.id, false) }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(ProgramCatalog.recovery.name, style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text, modifier = Modifier.weight(1f)); Tag(stringResource(R.string.programs_recommended), TagTone.Sage)
                                    }
                                    Text(ProgramCatalog.recovery.tagline + " " + stringResource(R.string.programs_day1_tonight), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                                }
                            }
                            catalog.filter { it.id in listOf("morning_routine", "sleeping_guide") }.forEach { p -> SupportRow(p.name, p.caption, p.sticker ?: R.drawable.fig_rebuilding, { vm.start(p.id); vm.open(p.id, true) }) }
                        }
                    }
                    DockSpacer(1)
                } else {
                    if (active.isNotEmpty()) Column {
                        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            SectionTitle(stringResource(R.string.programs_active))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { active.forEach { ActiveProgramCard(it, vm) } }
                    }
                    if (paused.isNotEmpty()) Column {
                        SectionHeader(stringResource(R.string.programs_paused))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { paused.forEach { p -> PausedCard(p, vm) } }
                    }
                    if (catalog.isNotEmpty()) Column {
                        SectionHeader(stringResource(R.string.programs_start))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // The row only opens the program — this screen's own lede says "Starting a task happens here, inside the program",
                            // and Home/Explore open a course the same way. Coupling start+open here made the row do nothing once 3 were active.
                            catalog.forEach { p -> SupportRow(p.name, p.caption, p.sticker ?: R.drawable.fig_rebuilding, { vm.open(p.id, p.kind == ProgramKind.Course) }) }
                        }
                        if (!answers.showsClarity) Text(stringResource(R.string.explore_clarity_hidden), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(top = 10.dp))
                    }
                    Tail(stringResource(R.string.programs_tail))
                    Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
                }
            }
        }
        if (empty) BottomDock { AppButton(stringResource(R.string.programs_start_30), { vm.start(ProgramCatalog.recovery.id); vm.open(ProgramCatalog.recovery.id, false) }) }
    }
}

@Composable
private fun ActiveProgramCard(p: ProgramProgress, vm: ProgramsViewModel) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val isCourse = p.program.kind == ProgramKind.Course
    val ends = LocalDate.now().plusDays((p.program.units.size - p.currentUnit).toLong()).format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault()))
    SurfaceCard {
        Column(Modifier.clickableWithHaptics(useDefaultIndication = false) { vm.open(p.program.id, isCourse) }, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(p.program.name, style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text, modifier = Modifier.weight(1f))
                if (p.todayDone) Tag(stringResource(R.string.program_done_today), TagTone.Sage) else Tag(stringResource(if (isCourse) R.string.programs_next_step else R.string.program_tonight), TagTone.SageAction)
            }
            Track(p.fraction)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isCourse) stringResource(R.string.programs_steps_done, p.doneCount, p.program.units.size) else stringResource(R.string.programs_day_of, p.currentUnit, p.program.units.size), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                Text(if (isCourse) p.program.caption else stringResource(R.string.programs_ends, ends), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
            }
            Text(buildAnnotatedString {
                withStyle(SpanStyle(color = c.text, fontWeight = FontWeight.SemiBold)) { append(stringResource(if (isCourse) R.string.programs_next_prefix else R.string.programs_tonight_prefix) + " ") }
                append(p.unit.title)
                if (p.todayDone) { append(" "); withStyle(SpanStyle(color = c.sageText)) { append("✓") } }
            }, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
        }
    }
}

@Composable
private fun PausedCard(p: ProgramProgress, vm: ProgramsViewModel) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    SurfaceCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(p.program.name, style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text, modifier = Modifier.weight(1f)); Tag(stringResource(R.string.programs_paused))
            }
            Track(p.fraction)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.programs_steps_done, p.doneCount, p.program.units.size), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                Text(stringResource(R.string.programs_no_rush), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
            }
            AppButton(stringResource(R.string.programs_resume), { vm.resume(p.program.id) }, variant = ButtonVariant.Secondary, fullWidth = false, height = 44.dp)
        }
    }
}
