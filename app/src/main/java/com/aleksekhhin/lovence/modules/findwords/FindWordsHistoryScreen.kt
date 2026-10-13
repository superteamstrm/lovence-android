package com.aleksekhhin.lovence.modules.findwords

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.findwords.FindWordsRepository
import com.aleksekhhin.lovence.domain.findwords.WordsRequest
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.AppSheet
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/** History (prototype FindWordsHistory.html): mode and tone, what they said, the one reply, what happened. Screenshots never. */
@Composable
fun FindWordsHistoryScreen(nav: NavigationManager = koinInject(), repo: FindWordsRepository = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val items by repo.history.collectAsStateWithLifecycle(initialValue = null)
    var confirm by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val fmt = java.text.SimpleDateFormat("EEE d MMM · HH:mm", java.util.Locale.getDefault())
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.fw_history), NavLeading.Back, nav::goBack) { if (!items.isNullOrEmpty()) TextLink(stringResource(R.string.fw_history_clear), { confirm = true }, small = true) }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
            val list = items ?: return@Column
            if (list.isEmpty()) PageHeader(stringResource(R.string.fw_history_empty), stringResource(R.string.fw_history_empty_body))
            else {
                PageHeader(stringResource(R.string.fw_history_lede), stringResource(R.string.fw_history_sub))
                list.forEach { r ->
                    SurfaceCard { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(fmt.format(java.util.Date(r.createdAt)), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                            Text(stringResource(r.mode.titleRes) + " · " + stringResource(r.tone.titleRes), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                        }
                        if (r.theirMessage.isNotBlank()) Text(r.theirMessage, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.text2)
                        Text("“${r.reply}”", style = t.yourWords, color = c.text)
                        Text(stringResource(when (r.outcome) { WordsRequest.Outcome.Copied -> R.string.fw_outcome_copied; WordsRequest.Outcome.NotCopied -> R.string.fw_outcome_not_copied; WordsRequest.Outcome.DidNotReply -> R.string.fw_outcome_no_reply }), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    } }
                }
            }
        }
    }
    if (confirm) AppSheet(stringResource(R.string.fw_history_clear_title), { confirm = false }) {
        Text(stringResource(R.string.fw_history_clear_body), style = t.callout, color = c.text2, modifier = Modifier.padding(bottom = 12.dp))
        AppButton(stringResource(R.string.fw_history_clear_confirm), { scope.launch { repo.clear() }; confirm = false }, variant = ButtonVariant.Sos)
        AppButton(stringResource(R.string.fw_history_keep), { confirm = false }, variant = ButtonVariant.Quiet)
    }
}
