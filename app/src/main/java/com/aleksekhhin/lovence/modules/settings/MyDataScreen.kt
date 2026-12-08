package com.aleksekhhin.lovence.modules.settings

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
import com.aleksekhhin.lovence.ui.components.SettingsRow
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.compose.koinInject
import kotlinx.coroutines.launch

/** 28 My data — per-tool retention, the coach's memory, export / reset / delete. Retention values are the designer's proposals. */
@Composable
fun MyDataScreen(nav: NavigationManager = koinInject(), actions: com.aleksekhhin.lovence.domain.data.DataActions = koinInject(), journal: com.aleksekhhin.lovence.domain.journal.JournalRepository = koinInject(), letters: com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository = koinInject(), reasons: com.aleksekhhin.lovence.domain.sos.ReasonsRepository = koinInject(), noContact: com.aleksekhhin.lovence.domain.nocontact.NoContactRepository = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var howAi by rememberSaveable { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val nJournal by journal.entries.collectAsStateWithLifecycle(emptyList())
    val nLetters by letters.letters.collectAsStateWithLifecycle(emptyList())
    val nReasons by reasons.reasons.collectAsStateWithLifecycle(emptyList())
    val nc by noContact.state.collectAsStateWithLifecycle(null)
    var confirm by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val draft = androidx.compose.runtime.remember { org.koin.core.context.GlobalContext.get().get<com.aleksekhhin.lovence.data.PreferencesRepository>().unsentDraft() != null }
    val keptForever = stringResource(R.string.md_kept_forever)
    val tools = listOf(
        Triple(R.drawable.icon_thought_journal, stringResource(R.string.md_tool_journal) to stringResource(R.string.md_tool_journal_sub, nJournal.size), keptForever),
        Triple(
            R.drawable.sticker_sos_unsent_jar,
            stringResource(R.string.md_tool_letters) to
                if (draft) stringResource(R.string.md_tool_letters_sub_draft, nLetters.size) else stringResource(R.string.md_tool_letters_sub, nLetters.size),
            keptForever,
        ),
        Triple(R.drawable.sticker_sos_reasons_note, stringResource(R.string.md_tool_reasons) to stringResource(R.string.md_tool_reasons_sub, nReasons.size), keptForever),
        Triple(R.drawable.icon_find_the_words, stringResource(R.string.md_tool_screenshots) to stringResource(R.string.md_tool_screenshots_sub), stringResource(R.string.md_kept_not)),
        Triple(R.drawable.icon_love_palm, stringResource(R.string.md_tool_palm) to stringResource(R.string.md_tool_palm_sub), stringResource(R.string.md_kept_text_only)),
        Triple(R.drawable.mood_calm, stringResource(R.string.md_tool_mood) to stringResource(R.string.md_tool_mood_sub), stringResource(R.string.md_kept_12_months)),
        Triple(
            R.drawable.icon_no_contact,
            stringResource(R.string.md_tool_nocontact) to (
                nc?.takeIf { it.isSetUp }?.let { stringResource(R.string.md_tool_nocontact_sub_counted, it.freeTotal, it.urgesHeldTotal, it.contactsTotal) }
                    ?: stringResource(R.string.md_tool_nocontact_sub)
                ),
            keptForever,
        ),
    )
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.mydata_title), NavLeading.Back, nav::goBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
            PageHeader(stringResource(R.string.md_h1), stringResource(R.string.md_lede))
            Column {
                SectionHeader(stringResource(R.string.md_per_tool))
                SurfaceCard(padding = false) {
                    tools.forEachIndexed { i, (res, titles, value) ->
                        Column {
                            if (i > 0) Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
                            Row(Modifier.fillMaxWidth().clickableWithHaptics { if (i == 1) nav.navigate(Route.Sos) }.heightIn(min = 52.dp).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Image(painterResource(res), null, Modifier.size(32.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(titles.first, style = t.callout.copy(fontWeight = FontWeight.Medium), color = c.text)
                                    Text(titles.second, style = t.footnote, color = c.textMuted, modifier = Modifier.padding(top = 1.dp))
                                }
                                Text(value, style = t.subhead, color = c.textMuted)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Text(stringResource(R.string.md_tool_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(top = 8.dp))
            }
            Column {
                SectionHeader(stringResource(R.string.md_coach))
                SurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.md_coach_body), style = t.callout, color = c.text2)
                        TextLink(stringResource(R.string.md_how_ai_works), { howAi = true }, small = true)
                    }
                }
            }
            Column {
                SectionHeader(stringResource(R.string.md_actions))
                SurfaceCard(padding = false) {
                    SettingsRow(stringResource(R.string.md_export), Icons.Default.Share, {
                        scope.launch {
                            val text = actions.exportText()
                            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(android.content.Intent.EXTRA_SUBJECT, ctx.getString(R.string.md_export_subject)); putExtra(android.content.Intent.EXTRA_TEXT, text) }
                            runCatching { ctx.startActivity(android.content.Intent.createChooser(send, null)) }
                        }
                    }, subtitle = stringResource(R.string.md_export_sub_local), first = true)
                    SettingsRow(stringResource(R.string.md_delete_all), Icons.Default.DeleteOutline, { confirm = 1 }, subtitle = stringResource(R.string.md_delete_all_sub), danger = true)
                }
            }
            Tail(stringResource(R.string.md_privacy_short)) { val ctx = androidx.compose.ui.platform.LocalContext.current; TextLink(stringResource(R.string.md_read), { com.aleksekhhin.lovence.domain.links.Links.open(ctx, com.aleksekhhin.lovence.domain.links.Links.PRIVACY) }, small = true) }
            Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
        }
    }
    if (howAi) com.aleksekhhin.lovence.ui.components.AppSheet(stringResource(R.string.md_how_ai_title), { howAi = false }) {
        Text(stringResource(R.string.md_how_ai_body), style = t.body, color = c.textMuted)
    }
    // "Asks twice. Can’t be undone." — two sheets, the second names what goes.
    if (confirm > 0) com.aleksekhhin.lovence.ui.components.AppSheet(stringResource(if (confirm == 1) R.string.md_confirm1_title else R.string.md_confirm2_title), { confirm = 0 }) {
        Text(stringResource(if (confirm == 1) R.string.md_confirm1_body else R.string.md_confirm2_body, nJournal.size, nLetters.size, nReasons.size), style = t.body, color = c.textMuted)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            com.aleksekhhin.lovence.ui.components.AppButton(stringResource(if (confirm == 1) R.string.md_confirm1_cta else R.string.md_confirm2_cta), {
                if (confirm == 1) confirm = 2 else { confirm = 0; scope.launch { actions.deleteAll(); nav.popToShell() } }
            }, variant = com.aleksekhhin.lovence.ui.components.ButtonVariant.Sos)
            com.aleksekhhin.lovence.ui.components.AppButton(stringResource(R.string.md_keep_my_data), { confirm = 0 }, variant = com.aleksekhhin.lovence.ui.components.ButtonVariant.Quiet)
        }
    }
}
