package com.aleksekhhin.lovence.modules.clarity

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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.aleksekhhin.lovence.modules.journal.ConsentNote
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonState
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.PaperTextField
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.Track
import com.aleksekhhin.lovence.ui.components.asValueAtEnd
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject
import kotlinx.coroutines.launch

private val MEMOS = listOf("Sunday mornings", "How they laughed at my jokes", "Being someone’s person", "Waiting hours for a reply", "Being told I was “too much”")

/** 33 Clarity day — Day 1 insight + kept line, Day 2 memory sort, Day 3 release message, Day 4 own your part, Day 14 letter. Content for the other days is pending. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClarityDayScreen(day: Int, nav: NavigationManager = koinInject(), prefs: com.aleksekhhin.lovence.data.PreferencesRepository = koinInject(), letters: com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository = koinInject(), progress: com.aleksekhhin.lovence.domain.clarity.ClarityProgress = koinInject()) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val kept = remember { prefs.clarityDay1Line() }
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val d = if (day in listOf(1, 2, 3, 4, 14)) day else 1
    val (eye, title, sub) = when (d) {
        2 -> Triple("Day 2 · Face the real breakup", "Sort the memories.", "Reality Check · one memory at a time")
        3 -> Triple("Day 3 · Love or fear?", "Write everything you wish you could say.", "Release Message · it won’t be sent. It gives the feeling a safe place to exist.")
        4 -> Triple("Day 4 · Own your part", "One moment you wish you could redo.", "Not to blame yourself. To see what you’d do differently.")
        14 -> Triple("Day 14 · Choose what happens next", "A letter to your Day 1 self.", "What do you want Day‑1 you to know?")
        else -> Triple("Day 1 · Break the contact loop", "Why the urge to text feels so strong.", "Insight Break · 2 min")
    }
    var want by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var letter by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var pile by rememberSaveable { mutableStateOf(MEMOS) }
    var miss by rememberSaveable { mutableStateOf(listOf<String>()) }
    var hurt by rememberSaveable { mutableStateOf(listOf<String>()) }
    val total = pile.size + miss.size + hurt.size
    val cta = when (d) {
        2 -> if (pile.isEmpty()) stringResource(R.string.cd_done_tonight) to true else if (pile.size == total) stringResource(R.string.cd_sort_n, total) to false else stringResource(R.string.cd_n_left, pile.size) to false
        3 -> stringResource(R.string.cd_keep_unsent) to true
        4 -> stringResource(R.string.common_save) to true
        14 -> stringResource(R.string.cd_keep_see_choices) to true
        else -> stringResource(R.string.cd_keep_for_day14) to true
    }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics(onClick = nav::goBack), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back), tint = c.text, modifier = Modifier.size(22.dp)) }
                Track(d / 14f, Modifier.weight(1f).padding(horizontal = 4.dp))
                Text(stringResource(R.string.common_n_of_m, d, 14), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(end = 8.dp))
            }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { Eyebrow(eye, accent = true); PageHeader(title, sub) }
                when (d) {
                    1 -> {
                        SurfaceCard(kind = SurfaceKind.Sage) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("After a breakup — or the end of a situationship — your brain keeps expecting the attention, messages and small rewards it was used to. When that disappears, the contrast feels like a crash.", style = t.callout.copy(lineHeight = 18.ssp), color = c.text)
                                Text("That’s one reason checking their profile or wanting to text can feel almost automatic.", style = t.callout.copy(lineHeight = 18.ssp), color = c.text)
                                Text("You don’t need to act on the feeling for it to pass.", style = t.yourWords, color = c.text)
                            }
                        }
                        Text(stringResource(R.string.cd_tonight_want), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.text2)
                        PaperTextField(want, { want = it }, label = stringResource(R.string.cd_tonight_want), placeholder = stringResource(R.string.cd_one_line), minLines = 1, maxLines = 3)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { listOf("To know if they miss me", "To stop checking", "To feel okay").forEach { s -> Tag(s, onClick = { want = s.asValueAtEnd() }) } }
                    }
                    2 -> {
                        Text("Your mind replays the good parts and trims what hurt. Put each memory where it really belongs.", style = t.callout, color = c.text2)
                        SurfaceCard {
                            if (pile.isNotEmpty()) Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(stringResource(R.string.common_n_of_m, total - pile.size + 1, total), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { repeat(total) { k -> Box(Modifier.size(6.dp).background(if (k < total - pile.size) c.accentWarm else c.tintStrong, CircleShape)) } }
                                }
                                Text("“${pile.first()}”", style = t.yourWordsList.copy(fontSize = 15.ssp, lineHeight = 21.ssp), color = c.text, modifier = Modifier.heightIn(min = 54.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AppButton(stringResource(R.string.cd_i_miss_this), { miss = miss + pile.first(); pile = pile.drop(1) }, Modifier.weight(1f), ButtonVariant.Secondary, height = 48.dp)
                                    AppButton(stringResource(R.string.cd_this_hurt), { hurt = hurt + pile.first(); pile = pile.drop(1) }, Modifier.weight(1f), ButtonVariant.Secondary, height = 48.dp)
                                }
                            } else Column {
                                Text(stringResource(R.string.cd_what_you_sorted), style = t.footnote, color = c.textMuted)
                                Text("“${miss.size} I miss. ${hurt.size} that hurt.”", style = t.yourWords, color = c.text, modifier = Modifier.padding(top = 2.dp))
                                Text(stringResource(R.string.cd_sorted_note), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.text2, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SortColumn(stringResource(R.string.cd_what_i_miss), miss, false, { m -> miss = miss - m; pile = listOf(m) + pile }, Modifier.weight(1f))
                            SortColumn(stringResource(R.string.cd_what_hurt), hurt, true, { m -> hurt = hurt - m; pile = listOf(m) + pile }, Modifier.weight(1f))
                        }
                        Text(stringResource(R.string.cd_sort_hint), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    3 -> {
                        PaperTextField(letter, { letter = it }, label = title, placeholder = stringResource(R.string.sos_vault_placeholder), minLines = 7, maxLines = 10)
                        Text(stringResource(R.string.cd_release_hint), style = t.footnote, color = c.textMuted)
                        ConsentNote(stringResource(R.string.cd_never_sent_lead), stringResource(R.string.cd_never_sent_body))
                    }
                    4 -> {
                        listOf(R.string.cd_what_happened to "The night I sent six messages in a row…", R.string.cd_instead_of to "Demanding an answer before midnight", R.string.cd_next_time to "Say I’m hurt, once — and put the phone down").forEach { (l, ph) ->
                            var v by rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
                            Text(stringResource(l), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.text2)
                            PaperTextField(v, { v = it }, label = stringResource(l), placeholder = ph, minLines = 2, maxLines = 4)
                        }
                    }
                    else -> {
                        SurfaceCard(kind = SurfaceKind.Blush) {
                            Column {
                                Text(stringResource(R.string.cd_on_day1_you_wrote), style = t.footnote, color = c.textMuted)
                                Text("“${kept?.first ?: "To know if they still think about me"}”", style = t.yourWords, color = c.text, modifier = Modifier.padding(top = 2.dp))
                                Text(kept?.let { java.text.SimpleDateFormat("EEEE d MMMM", java.util.Locale.ENGLISH).format(java.util.Date(it.second)) } ?: stringResource(R.string.cd_example_note), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.text2, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                        Text(stringResource(R.string.cd_dear_day1), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.text2)
                        PaperTextField(letter, { letter = it }, label = stringResource(R.string.cd_dear_day1), placeholder = stringResource(R.string.cd_start_anywhere), minLines = 5, maxLines = 9)
                        Text(stringResource(R.string.cd_next_choose), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
                    }
                }
                DockSpacer(1)
            }
        }
        BottomDock {
            AppButton(cta.first, {
                when (d) {
                    1 -> if (want.text.isNotBlank()) prefs.setClarityDay1Line(want.text.trim())
                    3 -> if (letter.text.isNotBlank()) scope.launch { letters.keep(letter.text) }   // Release message joins the unsent letters
                }
                progress.markDone(d)
                nav.goBack()
            }, state = if (cta.second) ButtonState.Default else ButtonState.Waiting)
        }
    }
}

@Composable
private fun SortColumn(title: String, items: List<String>, hurt: Boolean, onPutBack: (String) -> Unit, modifier: Modifier) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Column(modifier.heightIn(min = 120.dp).border(1.dp, c.divider, AppShapes.md).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("$title · ${items.size}".uppercase(), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted)
        items.forEach { m ->
            Box(Modifier.fillMaxWidth().heightIn(min = 44.dp).background(if (hurt) c.tint else c.surface, AppShapes.paper).border(1.5.dp, c.divider, AppShapes.paper).clip(AppShapes.paper).clickableWithHaptics { onPutBack(m) }.padding(horizontal = 10.dp, vertical = 8.dp), contentAlignment = Alignment.CenterStart) {
                Text(m, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.text)
            }
        }
    }
}
