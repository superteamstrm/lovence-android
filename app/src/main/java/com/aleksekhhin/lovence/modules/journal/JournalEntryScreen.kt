package com.aleksekhhin.lovence.modules.journal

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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.domain.journal.NewEntry
import com.aleksekhhin.lovence.domain.journal.nameDistortion
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.navigation.Route
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.OptionRow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.PaperTextField
import com.aleksekhhin.lovence.ui.components.SupportRow
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.asValueAtEnd
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

/** 09a/09b Journal entry — five steps: Situation → Thought → Feeling → Reframe → Reflection → Saved. Local state only. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalEntryScreen(nav: NavigationManager = koinInject(), vm: JournalViewModel = org.koin.androidx.compose.koinViewModel()) {
    val entries by vm.entries.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var step by rememberSaveable { mutableIntStateOf(0) }
    var trigger by rememberSaveable { mutableIntStateOf(-1) }
    var situation by rememberSaveable(stateSaver = androidx.compose.ui.text.input.TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var thought by rememberSaveable(stateSaver = androidx.compose.ui.text.input.TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    val feelings = rememberSaveable { mutableStateOf(setOf(0)) }
    var strength by rememberSaveable { mutableFloatStateOf(7f) }
    var reframe by rememberSaveable(stateSaver = androidx.compose.ui.text.input.TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    val triggers = androidx.compose.ui.res.stringArrayResource(R.array.je_triggers).toList()
    val feelingNames = androidx.compose.ui.res.stringArrayResource(R.array.je_feelings).toList()
    val pattern by vm.pattern.collectAsStateWithLifecycle()
    val feelingsChosen = feelingNames.filterIndexed { i, _ -> i in feelings.value }
    // Ask the coach as soon as the thought is written (step 2 → 3), so the answer is usually there by the Reframe step.
    androidx.compose.runtime.LaunchedEffect(step) { if (step >= 2) vm.askCoach(situation.text.ifBlank { triggers.getOrNull(trigger) ?: "" }, thought.text, feelingsChosen) }
    val distortion = pattern?.distortion ?: nameDistortion(thought.text)
    val timesThisWeek = (entries ?: emptyList()).count { it.distortion == distortion && it.createdAt >= System.currentTimeMillis() - 7L * 86_400_000 } + 1
    val pastReframe = (entries ?: emptyList()).firstOrNull { it.distortion == distortion }
    val strengthAfter = (strength.toInt() - 3).coerceAtLeast(1)
    fun saveEntry() = vm.save(NewEntry(situation.text.ifBlank { triggers.getOrNull(trigger) ?: "" }, thought.text, feelingNames.filterIndexed { i, _ -> i in feelings.value }, strength.toInt(), strengthAfter, distortion, reframe.text))
    val steps = listOf(R.string.je_step1 to R.string.je_t1, R.string.je_step2 to R.string.je_t2, R.string.je_step3 to R.string.je_t3, R.string.je_step4 to R.string.je_t4, R.string.je_step5 to R.string.je_t5, R.string.je_saved to R.string.je_t6)
    val subs = listOf(R.string.je_s1, R.string.je_s2, R.string.je_s3, R.string.je_s4, 0, R.string.je_s6)

    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(44.dp).clip(CircleShape).then(if (step in 1..4) Modifier.clickableWithHaptics { step-- } else Modifier), contentAlignment = Alignment.Center) {
                    if (step in 1..4) Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back), tint = c.text, modifier = Modifier.size(22.dp))
                }
                Track(((step + 1) / 5f).coerceAtMost(1f), Modifier.weight(1f).padding(horizontal = 4.dp))
                TextLink(stringResource(R.string.common_close), nav::goBack, small = true)
            }
            AnimatedContent(step, transitionSpec = { slideInHorizontally(AppMotion.standard()) { it / 4 } + fadeIn(AppMotion.standard()) togetherWith slideOutHorizontally(AppMotion.standard()) { -it / 4 } + fadeOut(AppMotion.standard()) }, label = "je") { s ->
                Column(Modifier.padding(horizontal = AppSpacing.md).padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Eyebrow(stringResource(steps[s].first), accent = true)
                        PageHeader(stringResource(steps[s].second), subs[s].takeIf { it != 0 }?.let { stringResource(it) })
                    }
                    when (s) {
                        0 -> {
                            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                triggers.forEachIndexed { i, l -> Tag(l, if (trigger == i) TagTone.Blush else TagTone.Neutral, onClick = { trigger = i }) }
                            }
                            FieldLabel(stringResource(R.string.je_or_your_words))
                            PaperTextField(situation, { situation = it }, label = stringResource(R.string.je_or_your_words), placeholder = stringResource(R.string.je_situation_placeholder), minLines = 3, maxLines = 5)
                            ConsentNote(stringResource(R.string.je_consent_lead), stringResource(R.string.je_consent_body))
                        }
                        1 -> {
                            PaperTextField(thought, { thought = it }, label = stringResource(R.string.je_t2), placeholder = stringResource(R.string.je_thought_placeholder), minLines = 4, maxLines = 6)
                            Text(stringResource(R.string.je_raw_hint), style = t.footnote, color = c.textMuted)
                        }
                        2 -> {
                            feelingNames.chunked(3).forEachIndexed { r, row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    row.forEachIndexed { k, f -> val i = r * 3 + k; FeelingChip(f, i in feelings.value, { feelings.value = if (i in feelings.value) feelings.value - i else feelings.value + i }, Modifier.weight(1f)) }
                                }
                            }
                            FieldLabel(stringResource(R.string.je_how_strong))
                            Slider(strength, { strength = it }, valueRange = 1f..10f, steps = 8, colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent, inactiveTrackColor = c.tint))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stringResource(R.string.je_barely), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                                Text(stringResource(R.string.je_n_of_10, strength.toInt()), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                                Text(stringResource(R.string.je_all_of_me), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                            }
                        }
                        3 -> {
                            SurfaceCard(kind = SurfaceKind.Blush) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        if (pattern == null) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                CircularProgressIndicator(Modifier.size(14.dp), color = c.accent, strokeWidth = 2.dp)
                                                Text(stringResource(R.string.je_coach_reading), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.textMuted)
                                            }
                                        } else Text(distortion, style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                                        Tag(stringResource(R.string.je_nth_time, timesThisWeek), TagTone.Blush)
                                    }
                                    Text(pattern?.explanation ?: stringResource(R.string.je_distortion_explainer, thought.text.ifBlank { "…" }), style = t.callout, color = c.text2)
                                }
                            }
                            FieldLabel(stringResource(R.string.je_truer_version))
                            PaperTextField(reframe, { reframe = it }, label = stringResource(R.string.je_truer_version), placeholder = "", minLines = 3, maxLines = 6)
                            val starter = pattern?.reframeStarter
                            if (starter != null && pastReframe == null && reframe.text.isEmpty()) { reframe = starter.asValueAtEnd(); Text(stringResource(R.string.je_starter_coach), style = t.footnote, color = c.textMuted) }
                            if (pastReframe != null) { if (reframe.text.isEmpty()) reframe = pastReframe.reframe.asValueAtEnd(); Text(stringResource(R.string.je_starter_hint, java.text.SimpleDateFormat("EEE d MMM", java.util.Locale.getDefault()).format(java.util.Date(pastReframe.createdAt))), style = t.footnote, color = c.textMuted) }
                        }
                        4 -> {
                            SurfaceCard(kind = SurfaceKind.Sage) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (pastReframe != null) {
                                        Text(stringResource(R.string.je_reflection_with_past, timesThisWeek, distortion.lowercase()), style = t.callout, color = c.text2)
                                        Text("“${pastReframe.reframe}”", style = t.yourWords, color = c.text)
                                        Text(stringResource(R.string.je_reflection_close), style = t.callout, color = c.text2)
                                    } else Text(stringResource(R.string.je_reflection_first, distortion.lowercase()), style = t.callout, color = c.text2)
                                    Text(stringResource(R.string.je_feeling_now, feelingNames.filterIndexed { i, _ -> i in feelings.value }.firstOrNull() ?: "—", strengthAfter, strength.toInt()), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                                }
                            }
                            Text(stringResource(R.string.je_scope), style = t.caption.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        else -> {
                            Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.empty_journal), null, Modifier.size(com.aleksekhhin.lovence.ui.theme.sdp(107)))
                                Text(java.text.SimpleDateFormat("EEE d MMM · HH:mm", java.util.Locale.getDefault()).format(java.util.Date()) + " · " + (feelingNames.filterIndexed { i, _ -> i in feelings.value }.firstOrNull() ?: "") + " ${strength.toInt()} → $strengthAfter", style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SupportRow(stringResource(R.string.je_breathe_minute), stringResource(R.string.je_breathe_minute_sub), R.drawable.fig_breathe, { nav.navigate(Route.Breathe) })
                                SupportRow(stringResource(R.string.je_log_urge), stringResource(R.string.je_log_urge_sub), R.drawable.fig_no_contact, { nav.navigate(Route.NoContact) })
                            }
                        }
                    }
                    DockSpacer(if (s == 4) 2 else 1)
                }
            }
        }
        BottomDock {
            val canContinue = when (step) { 0 -> trigger >= 0 || situation.text.isNotBlank(); 1 -> thought.text.isNotBlank(); 3 -> reframe.text.isNotBlank(); else -> true }
            AppButton(
                stringResource(when (step) { 0 -> if (canContinue) R.string.common_continue else R.string.je_waiting_situation; 1 -> if (canContinue) R.string.common_continue else R.string.je_waiting_thought; 3 -> R.string.je_save_reframe; 4 -> R.string.je_keep_entry; 5 -> R.string.je_back_to_journal; else -> R.string.common_continue }),
                { if (step == 4) { saveEntry(); step = 5 } else if (step < 5) step++ else nav.goBack() },
                state = if (canContinue) com.aleksekhhin.lovence.ui.components.ButtonState.Default else com.aleksekhhin.lovence.ui.components.ButtonState.Waiting,
            )
            if (step == 4) AppButton(stringResource(R.string.je_skip_step), { saveEntry(); step = 5 }, variant = ButtonVariant.Quiet)
        }
    }
}

@Composable
private fun FieldLabel(text: String) = Text(text, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.SemiBold), color = LovenceTheme.colors.text2)

/** `.opt.pick` in the feeling grid: centred label, no mark; selection = blush fill + clay outline. */
@Composable
private fun FeelingChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val c = LovenceTheme.colors
    Box(
        modifier.height(48.dp).background(if (selected) c.tint else c.surface, com.aleksekhhin.lovence.ui.theme.AppShapes.md)
            .border(1.dp, if (selected) c.accent else c.paperEdge, com.aleksekhhin.lovence.ui.theme.AppShapes.md).clip(com.aleksekhhin.lovence.ui.theme.AppShapes.md)
            .clickableWithHaptics(role = androidx.compose.ui.semantics.Role.Checkbox, onClick = onClick).padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, style = LovenceTheme.type.subhead.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium), color = if (selected) c.accentText else c.text, maxLines = 1, textAlign = TextAlign.Center) }
}
