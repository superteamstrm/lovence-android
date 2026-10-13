package com.aleksekhhin.lovence.modules.clarity

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.clarity.CScreen
import com.aleksekhhin.lovence.domain.clarity.ClarityContent
import com.aleksekhhin.lovence.domain.clarity.ClarityProgress
import com.aleksekhhin.lovence.domain.clarity.ClarityResults
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.Mood
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.PaperTextField
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

/** 33 Clarity · day, generic flow for days 5–13: one screen kind at a time, answers saved as the user goes, "Done" marks the day. */
@Composable
fun ClarityDayFlowScreen(day: Int, nav: NavigationManager = koinInject(), progress: ClarityProgress = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val content = ClarityContent.day(day) ?: return
    val state by progress.state.collectAsStateWithLifecycle()
    var step by rememberSaveable { mutableIntStateOf(0) }
    // One un-keyed state for the current screen, reset on advance. Keying on `step` handed the
    // button a stale delegate from the first composition (measured: commit() saw step 0's screen on every tap).
    var picks by rememberSaveable { mutableStateOf(setOf<Int>()) }
    var mood by rememberSaveable { mutableIntStateOf(0) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(-1) }
    val whenRows = List(6) { i -> rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(state.commitments.getOrNull(i)?.first ?: "")) } }
    val willRows = List(6) { i -> rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue(state.commitments.getOrNull(i)?.second ?: "")) } }
    val screen = content.screens[step.coerceIn(0, content.screens.lastIndex)]
    val last = step == content.screens.lastIndex
    LaunchedEffect(step) {
        val timer = screen as? CScreen.Timer ?: return@LaunchedEffect
        if (secondsLeft < 0) secondsLeft = timer.seconds
        while (secondsLeft > 0) { delay(1000); secondsLeft-- }
    }

    val ready = when (screen) {
        is CScreen.Single -> picks.isNotEmpty()
        is CScreen.Multi -> picks.size >= screen.min
        is CScreen.MoodRing -> mood > 0
        is CScreen.Timer -> secondsLeft == 0
        is CScreen.Commitments -> whenRows.zip(willRows).any { (w, i) -> w.value.text.isNotBlank() && i.value.text.isNotBlank() }
        else -> true
    }
    val cta = when (screen) {
        is CScreen.DayComplete -> stringResource(R.string.cdf_done_tonight)
        is CScreen.Commitments -> stringResource(R.string.cdf_save_changes)
        is CScreen.Result -> stringResource(ClarityResults.content(screen.kind, state.answers).ctaRes)
        is CScreen.Timer -> if (secondsLeft != 0) stringResource(R.string.cdf_seconds_left, secondsLeft.coerceAtLeast(0)) else stringResource(R.string.cdf_continue)
        else -> stringResource(R.string.cdf_continue)
    }
    // Reads `step` through its State delegate on every call: a local-function reference is memoised by the
    // Compose compiler, so values captured at the first composition (screen, last) would be stale here.
    fun commit() {
        val now = content.screens[step.coerceIn(0, content.screens.lastIndex)]
        when (now) {
            is CScreen.Single -> progress.answer(now.field, picks.map { now.optionIds[it] })
            is CScreen.Multi -> progress.answer(now.field, picks.sorted().map { now.optionIds[it] })
            is CScreen.MoodRing -> progress.mood(day, mood)
            is CScreen.Commitments -> progress.commitments(whenRows.zip(willRows).map { (w, i) -> w.value.text.trim() to i.value.text.trim() }.filter { it.first.isNotBlank() || it.second.isNotBlank() })
            else -> Unit
        }
        if (step >= content.screens.lastIndex) { progress.markDone(day); nav.goBack() } else { step++; picks = emptySet(); mood = 0; secondsLeft = -1 }
    }

    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics(onClick = { if (step > 0) step-- else nav.goBack() }), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back), tint = c.text, modifier = Modifier.size(22.dp)) }
                Track((step + 1) / content.screens.size.toFloat(), Modifier.weight(1f).padding(horizontal = 4.dp))
                Text(stringResource(R.string.common_n_of_m, day, 14), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(end = 8.dp))
            }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Eyebrow(stringResource(R.string.cdf_day_eyebrow, day, stringResource(content.title)), accent = true)
                when (screen) {
                    is CScreen.Single -> { PageHeader(stringResource(screen.question)); stringArrayResource(screen.options).forEachIndexed { i, o -> OptionRow(o, i in picks, { picks = setOf(i) }) } }
                    is CScreen.Multi -> {
                        PageHeader(stringResource(screen.question), screen.subtitle?.let { stringResource(it) } ?: screen.max?.let { stringResource(R.string.cdf_pick_up_to, it) })
                        stringArrayResource(screen.options).forEachIndexed { i, o -> OptionRow(o, i in picks, { picks = if (i in picks) picks - i else if (screen.max != null && picks.size >= screen.max) picks else picks + i }, multi = true) }
                    }
                    is CScreen.Insight -> {
                        Eyebrow(stringResource(R.string.cdf_insight))
                        PageHeader(stringResource(screen.title))
                        SurfaceCard(kind = SurfaceKind.Blush) { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { stringArrayResource(screen.paragraphs).forEach { Text(it, style = t.callout, color = c.text2) } } }
                    }
                    is CScreen.Result -> {
                        val r = ClarityResults.content(screen.kind, state.answers)
                        PageHeader(stringResource(r.titleRes))
                        SurfaceCard(kind = SurfaceKind.Sage) { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { r.paragraphs.forEachIndexed { i, p -> Text(stringResource(p), style = if (screen.kind.name == "Day12Message" && i == 1) t.yourWords else t.callout, color = if (screen.kind.name == "Day12Message" && i == 1) c.text else c.text2) } } }
                    }
                    is CScreen.MoodRing -> {
                        PageHeader(stringResource(R.string.cdf_mood_title), stringResource(R.string.cdf_mood_line))
                        MoodScale(mood) { mood = it }
                    }
                    is CScreen.MoodCompare -> {
                        PageHeader(stringResource(R.string.cdf_compare_title))
                        val first = state.moods.entries.minByOrNull { it.key }
                        SurfaceCard { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(stringResource(R.string.cdf_compare_day1), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted)
                            if (first != null) MoodScale(first.value, null) else Text(stringResource(R.string.cdf_no_mood_yet), style = t.callout, color = c.text2)
                            Text(stringResource(R.string.cdf_compare_today, day), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted)
                            MoodScale(mood) { mood = it; progress.mood(day, it) }
                        } }
                    }
                    is CScreen.Timer -> {
                        PageHeader(stringResource(screen.title), stringResource(screen.subtitle))
                        Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                            Text(if (secondsLeft != 0) "%d:%02d".format(secondsLeft.coerceAtLeast(0) / 60, secondsLeft.coerceAtLeast(0) % 60) else stringResource(R.string.cdf_timer_done), style = t.displayL.copy(fontSize = 34.ssp, lineHeight = 40.ssp), color = c.text)
                        }
                    }
                    is CScreen.Commitments -> {
                        PageHeader(stringResource(R.string.cdf_changes_title), stringResource(R.string.cdf_changes_line))
                        whenRows.indices.forEach { i ->
                            SurfaceCard { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PaperTextField(whenRows[i].value, { whenRows[i].value = it }, label = stringResource(R.string.cdf_when), placeholder = stringResource(R.string.cdf_when_placeholder), minLines = 1, maxLines = 2)
                                PaperTextField(willRows[i].value, { willRows[i].value = it }, label = stringResource(R.string.cdf_will), placeholder = stringResource(R.string.cdf_will_placeholder), minLines = 1, maxLines = 2)
                            } }
                        }
                    }
                    is CScreen.DayComplete -> {
                        PageHeader(stringResource(screen.title), stringResource(screen.body))
                        if (state.commitments.isNotEmpty() && day == 6) SurfaceCard(kind = SurfaceKind.Sage) { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Eyebrow(stringResource(R.string.cdf_my_changes), accent = true)
                            state.commitments.forEach { (w, i) -> Text(stringResource(R.string.cdf_commitment_line, w, i), style = t.callout, color = c.text2) }
                        } }
                    }
                }
                DockSpacer(1)
            }
        }
        BottomDock { AppButton(cta, { commit() }, state = if (ready) ButtonState.Default else ButtonState.Waiting) }
    }
}

/** Five faces, low → high. `onPick` null = read-only. */
@Composable
private fun MoodScale(value: Int, onPick: ((Int) -> Unit)?) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val faces = listOf(Mood.Sad, Mood.Tired, Mood.Uncertain, Mood.Calm, Mood.Hopeful)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        faces.forEachIndexed { i, m ->
            val v = i + 1
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f).clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).then(if (onPick != null) Modifier.clickableWithHaptics { onPick(v) } else Modifier).padding(vertical = 4.dp)) {
                Image(painterResource(m.faceRes), stringResource(m.labelRes), Modifier.size(48.dp).clip(CircleShape).then(if (value == v) Modifier.background(c.tint) else Modifier).padding(if (value == v) 0.dp else 4.dp))
                Text(stringResource(m.labelRes), style = t.caption.copy(fontWeight = if (value == v) FontWeight.SemiBold else FontWeight.Normal), color = if (value == v) c.text else c.textMuted, maxLines = 1, softWrap = false, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
