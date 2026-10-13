package com.aleksekhhin.lovence.modules.journal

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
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
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.Tag
import com.aleksekhhin.lovence.ui.components.TagTone
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.compose.koinInject

/** `.consent` block: lock icon + bold lead + body, on surface2. */
@Composable
fun ConsentNote(lead: String, body: String, modifier: Modifier = Modifier) {
    val c = LovenceTheme.colors
    Row(modifier.fillMaxWidth().background(c.surface2, AppShapes.md).padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(Icons.Default.Lock, null, tint = c.sageText, modifier = Modifier.padding(top = 1.dp).size(16.dp))
        Text(buildAnnotatedString { withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = c.text)) { append("$lead ") }; append(body) }, style = LovenceTheme.type.footnote, color = c.text2)
    }
}

/** 08 Thought Journal — new entry, this week's pattern, history; and its empty state (12a). Sample data; a toggle shows the empty state. */
@Composable
fun ThoughtJournalScreen(nav: NavigationManager = koinInject(), vm: JournalViewModel = org.koin.androidx.compose.koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    var open by androidx.compose.runtime.remember { mutableStateOf<com.aleksekhhin.lovence.domain.journal.JournalEntry?>(null) }
    val entries by vm.entries.collectAsStateWithLifecycle()
    if (entries == null) return Box(Modifier.fillMaxSize().background(c.bg))
    val empty = entries!!.isEmpty()
    val fmt = remember { java.text.SimpleDateFormat("EEE d MMM · HH:mm", java.util.Locale.getDefault()) }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar(stringResource(R.string.journal_title), NavLeading.Back, nav::goBack) { if (!empty) TextLink(stringResource(R.string.patterns_title), { nav.navigate(Route.Patterns) }, small = true) }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                PageHeader(stringResource(R.string.journal_h1), stringResource(if (empty) R.string.journal_lede_empty else R.string.journal_lede))
                if (empty) {
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(painterResource(R.drawable.empty_journal), null, Modifier.size(137.sdp))
                        Text(stringResource(R.string.journal_empty_h), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text, textAlign = TextAlign.Center)
                        Text(stringResource(R.string.journal_empty_sub), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center)
                    }
                    ConsentNote(stringResource(R.string.journal_private_lead), stringResource(R.string.journal_private_body))
                    DockSpacer(2)
                } else {
                    SurfaceCard(kind = SurfaceKind.Sage) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(stringResource(R.string.journal_whats_on_mind), style = t.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = c.text)
                            AppButton(stringResource(R.string.journal_new_entry), { nav.navigate(Route.JournalEntry) }, height = 52.dp)
                            Text(stringResource(R.string.journal_coach_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                        }
                    }
                    Column {
                        val weekAgo = System.currentTimeMillis() - 7L * 86_400_000
                        val thisWeek = entries!!.filter { it.createdAt >= weekAgo }
                        val counts = thisWeek.groupingBy { it.distortion }.eachCount().entries.sortedByDescending { it.value }
                        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            SectionTitle(stringResource(R.string.journal_this_week))
                            Text(stringResource(R.string.journal_n_entries, thisWeek.size), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                        }
                        SurfaceCard(kind = SurfaceKind.Blush) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (counts.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { counts.take(2).forEachIndexed { i, e -> Tag("${e.key} · ${e.value}×", if (i == 0) TagTone.Blush else TagTone.Neutral) } }
                                Text(
                                    if (counts.isEmpty()) stringResource(R.string.journal_week_quiet)
                                    else androidx.compose.ui.res.pluralStringResource(R.plurals.journal_week_reflection, counts.first().value, counts.first().value, counts.first().key.lowercase()),
                                    style = t.yourWords, color = c.text,
                                )
                            }
                        }
                    }
                    Column {
                        SectionHeader(stringResource(R.string.journal_entries), stringResource(R.string.journal_all_n, entries!!.size), { })
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            entries!!.take(10).forEach { e -> EntryCard(fmt.format(java.util.Date(e.createdAt)), e.feelings.firstOrNull() ?: "", e.situation, "“${e.thought}”", e.reframe, { open = e }) }
                        }
                    }
                    Tail(stringResource(R.string.profile_tail)) { TextLink(stringResource(R.string.roadmap_talk_human), { nav.navigate(Route.Safety) }, small = true) }
                    Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
                }
            }
        }
        if (empty) BottomDock {
            AppButton(stringResource(R.string.journal_write_first), { nav.navigate(Route.JournalEntry) })
            AppButton(stringResource(R.string.journal_not_now_breathe), { nav.navigate(Route.Breathe) }, variant = ButtonVariant.Quiet)
        }
        open?.let { e -> EntrySheet(e) { open = null } }
    }
}

@Composable
private fun EntrySheet(e: com.aleksekhhin.lovence.domain.journal.JournalEntry, onDismiss: () -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    com.aleksekhhin.lovence.ui.components.AppSheet(java.text.SimpleDateFormat("EEE d MMM · HH:mm", java.util.Locale.getDefault()).format(java.util.Date(e.createdAt)), onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (e.situation.isNotBlank()) Text(e.situation, style = t.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.text)
            Text("“${e.thought}”", style = t.yourWords, color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { e.feelings.forEach { Tag(it) }; Tag(e.distortion, com.aleksekhhin.lovence.ui.components.TagTone.Blush) }
            if (e.reframe.isNotBlank()) { Text(stringResource(R.string.je_truer_version), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.textMuted); Text(e.reframe, style = t.callout, color = c.text2) }
            Text(stringResource(R.string.je_feeling_now, e.feelings.firstOrNull() ?: "—", e.strengthAfter, e.strengthBefore), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
        }
    }
}

@Composable
private fun EntryCard(when_: String, feeling: String, situation: String, thought: String, reframe: String, onClick: () -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    SurfaceCard {
        Column(Modifier.clickableWithHaptics(useDefaultIndication = false, onClick = onClick), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(when_, style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                Tag(feeling)
            }
            Text(situation, style = t.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.text)
            Text(buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = c.text2)) { append(stringResource(R.string.journal_thought_label) + " ") }; append("$thought ")
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = c.sageText)) { append(stringResource(R.string.journal_reframe_label) + " ") }; append(reframe)
            }, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted)
        }
    }
}
