package com.aleksekhhin.lovence.modules.journal

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.data.PreferencesRepository
import com.aleksekhhin.lovence.domain.patterns.PatternsRange
import com.aleksekhhin.lovence.domain.patterns.PatternsReport
import com.aleksekhhin.lovence.domain.patterns.PatternsReportBuilder
import com.aleksekhhin.lovence.domain.patterns.Suggestion
import com.aleksekhhin.lovence.domain.patterns.Trend
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.Mood
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SectionNote
import com.aleksekhhin.lovence.ui.components.SectionTitle
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Plain-text share with no numbers about them (prototype: "Share (no numbers about them)"). */
fun shareText(ctx: android.content.Context, text: String) {
    val i = android.content.Intent(android.content.Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, text) }
    runCatching { ctx.startActivity(android.content.Intent.createChooser(i, null)) }
}

private fun time(hour: Int, minute: Int = 0): String = LocalTime.of(hour, minute).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
private fun hourRange(hour: Int) = "${time(hour)} – ${time((hour + 1) % 24, 59)}"
private fun dayMonth(day: Long): String = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("d MMM"))
private fun intervalText(start: Long, end: Long): String {
    val s = LocalDate.ofEpochDay(start); val e = LocalDate.ofEpochDay(end)
    return if (s.month == e.month && s.year == e.year) "${s.dayOfMonth}–${dayMonth(end)}" else "${dayMonth(start)} – ${dayMonth(end)}"
}
private fun moodOf(level: Int) = when (level) { 4 -> Mood.Hopeful; 3 -> Mood.Calm; 2 -> Mood.Uncertain; 1 -> Mood.Tired; else -> Mood.Sad }

/** 19 Patterns report v2 — coach narrative on a sage band, hour chart, mood faces on a valence line, thoughts, space kept, one action. All numbers come from `PatternsEngine`; empty sections are left out, like iOS. */
@Composable
fun PatternsScreen(nav: NavigationManager = koinInject(), builder: PatternsReportBuilder = koinInject(), prefs: PreferencesRepository = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var seg by rememberSaveable { mutableStateOf(0) }
    var later by rememberSaveable { mutableStateOf(false) }
    val ctx = LocalContext.current
    val shareLine = stringResource(R.string.pt_share_line)
    val range = PatternsRange.entries[seg]
    val report by remember(range) { builder.report(range) }.collectAsState(null)
    val allStart by remember { builder.earliestDay() }.collectAsState(null)
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.profile_patterns), NavLeading.Back, nav::goBack) {
            Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics { shareText(ctx, shareLine) }, contentAlignment = Alignment.Center) { Icon(Icons.Default.Share, stringResource(R.string.milestone_share), tint = c.text, modifier = Modifier.size(20.dp)) }
        }
        val r = report ?: return@Column
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                Row(Modifier.fillMaxWidth().background(c.surface2, AppShapes.paper).padding(3.dp)) {
                    listOf(stringResource(R.string.pt_seg_week), stringResource(R.string.pt_seg_month), stringResource(R.string.pt_seg_since, dayMonth(allStart ?: r.startDay))).forEachIndexed { i, label ->
                        val on = seg == i
                        Box(Modifier.weight(1f).height(34.dp).background(if (on) c.surface else Color.Transparent, RoundedCornerShape(9.dp)).clip(RoundedCornerShape(9.dp)).clickableWithHaptics(useDefaultIndication = false) { seg = i }, contentAlignment = Alignment.Center) {
                            Text(label, style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = if (on) c.text else c.textMuted)
                        }
                    }
                }
                PageHeader(stringResource(R.string.pt_h1, intervalText(r.startDay, r.endDay)), stringResource(R.string.pt_lede))
            }
            Column(Modifier.fillMaxWidth().background(c.sageStrong).padding(horizontal = AppSpacing.md, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(leadText(r), style = t.displayM, color = c.text)
                Text(storyText(r), style = t.body.copy(lineHeight = 19.ssp), color = c.text)
            }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                if (r.hasData) {
                    Column {
                        SectionHeader(stringResource(R.string.pt_when_it_hits)) { SectionNote(stringResource(R.string.pt_sos_journal_by_hour)) }
                        SurfaceCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                HourChart(r.hours, prefs)
                                val peak = r.peakHour
                                Text(if (r.totalMoments >= 3 && peak != null) stringResource(R.string.pt_peak, hourRange(peak)) else stringResource(R.string.pt_when_few), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                            }
                        }
                    }
                    Column {
                        SectionHeader(stringResource(R.string.pt_how_heart_felt)) { SectionNote(stringResource(R.string.pt_checkins, r.checkInDays, r.rangeDays)) }
                        if (r.checkInDays > 0) MoodLine(r) else Text(stringResource(R.string.pt_mood_empty), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                    }
                    if (r.thoughts.isNotEmpty()) Column {
                        SectionHeader(stringResource(R.string.pt_thoughts_back), stringResource(R.string.pt_journal_link), { nav.navigate(Route.ThoughtJournal) })
                        Column {
                            r.thoughts.forEach { th ->
                                ThoughtLine("“${th.latestThought}”", stringResource(R.string.pt_thought_meta, th.distortion, th.count), if (th.easedEachTime) stringResource(R.string.pt_eased_tag) else null) { nav.navigate(Route.ThoughtJournal) }
                            }
                        }
                    }
                    Column {
                        SectionHeader(stringResource(R.string.pt_space_kept), stringResource(R.string.pt_nocontact_link), { nav.navigate(Route.NoContact) })
                        Row(Modifier.fillMaxWidth().background(c.sageSoft, AppShapes.lg).padding(vertical = 16.dp, horizontal = 4.dp)) {
                            val free = r.kept.contactFreeDays
                            val stats = listOfNotNull(free?.let { "$it/${r.kept.daysCounted}" to R.string.pt_contact_free }, "${r.kept.urgesHeld}" to R.string.pt_urges_held, "${r.kept.lettersKept}" to R.string.pt_letters_kept)
                            stats.forEachIndexed { i, (n, l) ->
                                if (i > 0) Box(Modifier.width(1.dp).height(44.dp).background(c.sageText.copy(alpha = .22f)))
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(n, style = t.displayL.copy(fontSize = 24.ssp, lineHeight = 27.ssp), color = c.sageText)
                                    Text(stringResource(l), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.sageText, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }
                AnimatedContent(later, transitionSpec = { fadeIn(AppMotion.standard()) togetherWith fadeOut(AppMotion.standard()) }, label = "ptAction") { isLater ->
                    if (!isLater) Column(Modifier.fillMaxWidth().background(c.accent, AppShapes.lg).padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.pt_one_thing), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.onAccent)
                        val s = r.suggestion
                        val body = when (s) {
                            is Suggestion.BreatheBefore -> stringResource(R.string.pt_try_breathe, time(s.hour), time((s.hour + 23) % 24, 30))
                            is Suggestion.Journal -> stringResource(R.string.pt_try_journal, s.distortion)
                            Suggestion.CheckIn -> stringResource(R.string.pt_try_checkin)
                        }
                        val action = when (s) { is Suggestion.BreatheBefore -> R.string.pt_breathe_now; is Suggestion.Journal -> R.string.pt_new_entry; Suggestion.CheckIn -> R.string.pt_check_in }
                        Text(body, style = t.callout, color = c.tint2)
                        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.height(44.dp).background(c.surface, AppShapes.pill).clip(AppShapes.pill).clickableWithHaptics {
                                when (s) { is Suggestion.BreatheBefore -> nav.navigate(Route.Breathe); is Suggestion.Journal -> nav.navigate(Route.JournalEntry); Suggestion.CheckIn -> nav.popToShell() }
                            }.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) { Text(stringResource(action), style = t.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.accentText) }
                            Box(Modifier.height(44.dp).clip(AppShapes.pill).clickableWithHaptics(useDefaultIndication = false) { later = true }.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) { Text(stringResource(R.string.pt_not_now), style = t.subhead, color = c.onAccent) }
                        }
                    } else Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.pt_keep_week), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted, modifier = Modifier.weight(1f))
                        TextLink(stringResource(R.string.pt_undo), { later = false }, small = true)
                    }
                }
                Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Image(painterResource(R.drawable.sprig_olive_small), null, Modifier.size(40.dp, 31.dp).alpha(.9f))
                    val closing = when { r.checkInDays == 0 -> stringResource(R.string.pt_closing_none); r.hadHardDays -> stringResource(R.string.pt_closing_hard, r.checkInDays, r.rangeDays); else -> stringResource(R.string.pt_closing, r.checkInDays, r.rangeDays) }
                    Text(closing, style = t.yourWordsList, color = c.text, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.pt_signature), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                }
                Text(stringResource(R.string.profile_tail), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
            }
        }
    }
}

@Composable
private fun leadText(r: PatternsReport): String = stringResource(when {
    !r.hasData && r.sosCount == 0 -> R.string.pt_lead_empty
    r.trend == Trend.Up -> R.string.pt_lead_up
    r.trend == Trend.Down -> R.string.pt_lead_down
    r.trend == Trend.Even -> R.string.pt_lead_even
    else -> R.string.pt_lead_unknown
})

@Composable
private fun storyText(r: PatternsReport): String {
    val s = mutableListOf<String>()
    if (r.sosCount == 1) s += stringResource(R.string.pt_story_sos_one)
    else if (r.sosCount > 1) s += stringResource(if (r.sosMostlyLate) R.string.pt_story_sos_late else R.string.pt_story_sos, r.sosCount)
    if (r.kept.lettersKept == 1) s += stringResource(R.string.pt_story_letter_one)
    else if (r.kept.lettersKept > 1) s += stringResource(R.string.pt_story_letters, r.kept.lettersKept)
    when (r.trend) { Trend.Up -> s += stringResource(R.string.pt_story_mood_up); Trend.Down -> s += stringResource(R.string.pt_story_mood_down); Trend.Even -> s += stringResource(R.string.pt_story_mood_even); Trend.Unknown -> Unit }
    r.thoughts.firstOrNull()?.takeIf { it.count > 1 }?.let { top ->
        s += stringResource(R.string.pt_story_thought, top.distortion, top.count)
        if (top.easedEachTime) s += stringResource(R.string.pt_story_eased)
    }
    return if (s.isEmpty()) stringResource(R.string.pt_story_empty) else s.joinToString(" ")
}

/** `.pt-chart`: 24 columns, one clay tone, height = count / max; sage track under the baseline = the user's quiet hours. */
@Composable
private fun HourChart(hours: List<Int>, prefs: PreferencesRepository) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val max = (hours.maxOrNull() ?: 0).coerceAtLeast(1)
    val quietOn = remember { prefs.notificationFlag("quiet", true) }
    val from = remember { prefs.quietFrom() }; val until = remember { prefs.quietUntil() }
    fun quiet(h: Int) = if (from <= until) h in from until until else h >= from || h < until
    Column {
        Row(Modifier.fillMaxWidth().height(76.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
            hours.forEach { n ->
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
                    if (n > 0) Box(Modifier.fillMaxWidth().fillMaxHeight((n.toFloat() / max).coerceAtLeast(.1f)).background(c.accentWarm, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.divider))
        if (quietOn) {
            Row(Modifier.fillMaxWidth().padding(top = 6.dp).height(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(24) { h -> Box(Modifier.weight(1f).fillMaxHeight().background(if (quiet(h)) c.sageText else Color.Transparent, RoundedCornerShape(2.dp))) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("0", "6", "12", "18", "23").forEach { Text(it, style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted) }
        }
        if (quietOn) Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.NightsStay, null, tint = c.sageText, modifier = Modifier.size(12.dp))
            Text(stringResource(R.string.pt_quiet_legend, time(from), time(until)), style = t.caption.copy(fontWeight = FontWeight.SemiBold), color = c.sageText)
        }
    }
}

/** `.pt-mood`: up to seven faces on a dashed valence line (hopeful top, sad bottom); a stretch without a check-in leaves a gap. */
@Composable
private fun MoodLine(r: PatternsReport) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val points = r.mood
    Box(Modifier.fillMaxWidth()) {
        val sage = c.sage
        Canvas(Modifier.fillMaxWidth().height(72.dp)) {
            val stepX = size.width / points.size.coerceAtLeast(1)
            val path = Path(); var started = false
            points.forEachIndexed { i, p ->
                val lvl = p.level ?: return@forEachIndexed
                val x = stepX * i + stepX / 2; val y = 16.dp.toPx() + (4 - lvl) * 10.dp.toPx()
                if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y)
            }
            drawPath(path, sage, style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))))
        }
        Row(Modifier.fillMaxWidth()) {
            points.forEach { p ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    val lvl = p.level
                    if (lvl != null) {
                        val m = moodOf(lvl)
                        Image(painterResource(m.faceRes), stringResource(m.labelRes), Modifier.padding(top = ((4 - lvl) * 10).dp).size(32.dp))
                        Spacer(Modifier.height((lvl * 10).dp))
                    } else Spacer(Modifier.height(72.dp))
                    Text(p.label, style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun ThoughtLine(quote: String, meta: String, tag: String?, onClick: () -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Column {
        Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
        Row(Modifier.fillMaxWidth().clickableWithHaptics(useDefaultIndication = false, onClick = onClick).padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(quote, style = t.yourWordsList, color = c.text)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(meta, style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    if (tag != null) Tag(tag, TagTone.Sage)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}
