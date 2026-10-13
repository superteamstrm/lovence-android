package com.aleksekhhin.lovence.modules.programs

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import com.aleksekhhin.lovence.domain.programs.ProgramCatalog
import com.aleksekhhin.lovence.domain.programs.ProgramStatus
import com.aleksekhhin.lovence.domain.programs.UnitStatus
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.StepRow
import com.aleksekhhin.lovence.ui.components.StepState
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.androidx.compose.koinViewModel

/** 15 Course — steps from the catalog with real done/now/locked states; Continue opens the current step. */
@Composable
fun CourseScreen(id: String, vm: ProgramsViewModel = koinViewModel()) {
    val all by vm.progress.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val program = ProgramCatalog.byId(id) ?: run { androidx.compose.runtime.LaunchedEffect(Unit) { vm.back() }; return }
    val p = all?.firstOrNull { it.program.id == program.id }
    val current = p?.currentUnit ?: 1
    val done = p?.doneCount ?: 0
    val prefs = org.koin.compose.koinInject<com.aleksekhhin.lovence.data.PreferencesRepository>()
    var saved by androidx.compose.runtime.remember(program.id) { androidx.compose.runtime.mutableStateOf(program.id in prefs.savedCourses()) }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar(stringResource(R.string.course_title), NavLeading.Back, vm::back) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Bookmark → the "Saved for later" list (iOS FavoritesStore).
                    Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics { saved = prefs.toggleSavedCourse(program.id) }, contentAlignment = Alignment.Center) {
                        Icon(if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, stringResource(if (saved) R.string.cl_unsave else R.string.cl_save), tint = c.text)
                    }
                    if (p != null) Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics { if (p.status == ProgramStatus.Active) vm.pause(program.id) else vm.resume(program.id) }, contentAlignment = Alignment.Center) {
                        Icon(if (p.status == ProgramStatus.Active) Icons.Default.Pause else Icons.Default.PlayArrow, stringResource(if (p.status == ProgramStatus.Active) R.string.programs_pause else R.string.programs_resume), tint = c.text)
                    }
                }
            }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                // Figma draws a hairline around the cover; the HTML prototype dropped it (its .hero border is the placeholder
                // dashed box, switched off inline once a real image is in). Following Figma.
                Image(painterResource(program.cover ?: R.drawable.cover_rebuilding), null, Modifier.fillMaxWidth().height(122.sdp).clip(AppShapes.lg).border(1.dp, c.divider, AppShapes.lg), contentScale = ContentScale.Crop)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(program.name, style = t.displayL.copy(fontSize = 21.ssp, lineHeight = 26.ssp), color = c.text)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Text(program.caption, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                        Text(stringResource(R.string.course_n_done, done, program.units.size), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    Track(done / program.units.size.toFloat())
                }
                if (program.about.isNotBlank()) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { Eyebrow(stringResource(R.string.course_about)); Text(program.about, style = t.callout, color = c.text2) }
                Column {
                    SectionHeader(stringResource(R.string.course_steps))
                    SurfaceCard {
                        program.units.forEachIndexed { i, u ->
                            val n = i + 1
                            val st = when { p?.units?.get(n) == UnitStatus.Done -> StepState.Done; n == current -> StepState.Now; else -> StepState.Locked }
                            StepRow(n, u.title, st, if (st != StepState.Locked) ({ vm.navigate(Route.Lesson("${program.id}:$n")) }) else null, subtitle = u.subtitle, duration = u.minutes?.let { "$it min" }, first = i == 0)
                        }
                    }
                }
                DockSpacer(1)
            }
        }
        BottomDock {
            if (done >= program.units.size) AppButton(stringResource(R.string.course_finished), vm::back)
            else AppButton(stringResource(R.string.course_continue_step, current), { if (p == null) vm.start(program.id); vm.navigate(Route.Lesson("${program.id}:$current")) })
        }
    }
}
