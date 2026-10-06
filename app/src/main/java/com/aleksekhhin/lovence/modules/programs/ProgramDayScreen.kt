package com.aleksekhhin.lovence.modules.programs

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.programs.ProgramCatalog
import com.aleksekhhin.lovence.domain.programs.UnitStatus
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.StepRow
import com.aleksekhhin.lovence.ui.components.StepState
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.androidx.compose.koinViewModel

/** 14 Program day — where Start lives: real day, ticks from progress, "Not tonight" skips without guilt. */
@Composable
fun ProgramDayScreen(id: String, vm: ProgramsViewModel = koinViewModel()) {
    val all by vm.progress.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val program = ProgramCatalog.byId(id) ?: ProgramCatalog.recovery
    val p = all?.firstOrNull { it.program.id == program.id }
    val day = p?.currentUnit ?: 1
    val unit = program.units[day - 1]
    val status = p?.units?.get(day)
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar(program.name, NavLeading.Back, vm::back) {
                if (p != null) Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics { vm.pause(program.id); vm.back() }, contentAlignment = Alignment.Center) { Icon(Icons.Default.Pause, stringResource(R.string.programs_pause), tint = c.text) }
            }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.programs_day_of, day, program.units.size), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted)
                        Text(stringResource(R.string.programs_done_skipped, p?.doneCount ?: 0, p?.skippedCount ?: 0), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(program.units.size) { i ->
                            val u = i + 1
                            val col = when { u == day -> c.accent; p?.units?.get(u) == UnitStatus.Done -> c.accentWarm; else -> c.tintStrong }
                            Box(Modifier.weight(1f).height(6.dp).background(col, RoundedCornerShape(3.dp)))
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Eyebrow(unit.eyebrow ?: stringResource(R.string.program_tonight), accent = true)
                    PageHeader(unit.title, unit.lede ?: "")
                }
                if (unit.body != null) Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    com.aleksekhhin.lovence.ui.components.paragraphs(unit.body).forEach { Text(com.aleksekhhin.lovence.ui.components.boldMarkdown(it), style = t.body.copy(lineHeight = 20.ssp), color = c.text) }
                }
                if (unit.why != null) SurfaceCard(kind = SurfaceKind.Blush) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { Eyebrow(stringResource(R.string.pd_why), accent = true); Text(com.aleksekhhin.lovence.ui.components.boldMarkdown(unit.why), style = t.callout, color = c.text2) }
                }
                if (unit.example != null) Text("“${unit.example}”", style = t.yourWords, color = c.text)
                if (unit.takeaways != null) SurfaceCard(kind = SurfaceKind.Sage) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { Eyebrow(stringResource(R.string.pd_takeaways), accent = true); Text(com.aleksekhhin.lovence.ui.components.boldMarkdown(unit.takeaways), style = t.callout, color = c.text2) }
                }
                if (unit.how.isNotEmpty()) Column {
                    SectionHeader(stringResource(R.string.pd_how))
                    SurfaceCard { unit.how.forEachIndexed { i, (title, dur) -> StepRow(i + 1, title, StepState.Next, duration = dur, first = i == 0) } }
                }
                if (unit.mission != null) Column {
                    SectionHeader(stringResource(R.string.pd_mission))
                    SurfaceCard { Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { Text(unit.mission.first, style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text); Text(unit.mission.second, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted) } }
                }
                DockSpacer(2)
            }
        }
        BottomDock {
            when (status) {
                UnitStatus.Done -> AppButton(stringResource(R.string.pd_done_tonight), vm::back)
                UnitStatus.Skipped -> AppButton(stringResource(R.string.pd_do_it_anyway), { vm.done(program.id, day) })
                null -> {
                    AppButton(if (unit.minutes != null) stringResource(R.string.pd_start, unit.minutes) else stringResource(R.string.pd_start_plain), { if (p == null) vm.start(program.id); vm.done(program.id, day) })
                    AppButton(stringResource(R.string.pd_not_tonight), { if (p != null) vm.skip(program.id, day); vm.back() }, variant = ButtonVariant.Quiet)
                }
            }
        }
    }
}
