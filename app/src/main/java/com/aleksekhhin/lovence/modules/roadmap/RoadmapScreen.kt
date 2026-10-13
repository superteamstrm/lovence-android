package com.aleksekhhin.lovence.modules.roadmap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

/** 11 Roadmap — five stages as verbs; current stage card with what helps now; attachment lens marked as a hypothesis. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoadmapScreen(nav: NavigationManager = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var howRead by rememberSaveable { mutableStateOf(false) }
    val answers by org.koin.compose.koinInject<com.aleksekhhin.lovence.domain.profile.ProfileRepository>().answers.collectAsStateWithLifecycle()
    val current = answers.stage.ordinal
    val stages = listOf(R.string.stage_feel to R.string.stage_feel_sub, R.string.stage_understand to R.string.stage_understand_sub, R.string.stage_rebuild to R.string.stage_rebuild_sub, R.string.stage_grow to R.string.stage_grow_sub, R.string.stage_open to R.string.stage_open_sub)
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.roadmap_title), NavLeading.Back, nav::goBack) { TextLink(stringResource(R.string.roadmap_retake), { nav.navigate(Route.Onboarding) }, small = true) }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
            PageHeader(stringResource(R.string.roadmap_h1), stringResource(R.string.roadmap_lede))
            SurfaceCard(kind = SurfaceKind.Sage) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(answers.stage.nameRes), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                        Text(answers.completedAt?.let { stringResource(R.string.roadmap_here_since, java.text.SimpleDateFormat("d MMM", java.util.Locale.getDefault()).format(java.util.Date(it))) } ?: "", style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    Text(stringResource(if (answers.stage == com.aleksekhhin.lovence.domain.profile.Stage.Feel) R.string.roadmap_feel_body else answers.stage.lineRes), style = t.callout, color = c.text2)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.roadmap_what_helps), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Tag(stringResource(R.string.tab_sos), TagTone.SageAction, onClick = nav::restartSos)
                            Tag(stringResource(R.string.tool_breathe), TagTone.SageAction, onClick = { nav.navigate(Route.Breathe) })
                            Tag(stringResource(R.string.tool_no_contact), TagTone.SageAction, onClick = { nav.navigate(Route.NoContact) })
                            Tag(stringResource(R.string.tool_journal), onClick = { nav.navigate(Route.ThoughtJournal) })
                        }
                    }
                    TextLink(stringResource(R.string.roadmap_tonight_task), { nav.navigate(Route.ProgramDay(com.aleksekhhin.lovence.domain.programs.ProgramCatalog.RECOVERY_ID)) }, Modifier.padding(start = 0.dp), small = false)
                }
            }
            Column {
                SectionHeader(stringResource(R.string.roadmap_the_path))
                SurfaceCard {
                    stages.forEachIndexed { i, (nameRes, subRes) ->
                        val now = i == current
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                            val dash = c.tintStrong
                            Box(Modifier.size(28.dp).then(if (i > 0) Modifier.drawBehind { drawLine(dash, Offset(size.width / 2, -14.dp.toPx() - 10.dp.toPx()), Offset(size.width / 2, -2.dp.toPx()), 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))) } else Modifier)
                                .background(if (now) c.accent else c.surface, CircleShape).border(2.dp, if (now) c.accent else c.tintStrong, CircleShape), contentAlignment = Alignment.Center) { }
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(nameRes), style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = if (now) c.text else c.textMuted, modifier = Modifier.padding(top = 2.dp))
                                Text(stringResource(subRes), style = t.footnote, color = c.textMuted, modifier = Modifier.padding(top = 1.dp))
                            }
                            Text(when (i) { 0 -> stringResource(R.string.roadmap_now); 1 -> stringResource(R.string.roadmap_next); else -> "" }, style = t.caption.copy(fontWeight = FontWeight.SemiBold), color = if (now) c.accentText else c.textMuted, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().background(c.surface, AppShapes.lg).border(1.dp, c.divider, AppShapes.lg).padding(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.roadmap_attachment), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                        Tag(stringResource(R.string.roadmap_hypothesis))
                    }
                    Text(stringResource(R.string.roadmap_attachment_body), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                    TextLink(stringResource(R.string.roadmap_how_we_read), { howRead = true }, small = true)
                }
            }
            Tail(stringResource(R.string.profile_tail)) { TextLink(stringResource(R.string.roadmap_talk_human), { nav.navigate(Route.Safety) }, small = true) }
            Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
        }
    }
    if (howRead) com.aleksekhhin.lovence.ui.components.AppSheet(stringResource(R.string.roadmap_how_we_read), { howRead = false }) {
        Text(stringResource(R.string.roadmap_lens_sheet_body), style = t.body, color = c.textMuted)
        Text(stringResource(R.string.roadmap_lens_sheet_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(top = 10.dp))
    }
}
