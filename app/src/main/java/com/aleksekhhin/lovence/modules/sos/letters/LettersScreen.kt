package com.aleksekhhin.lovence.modules.sos.letters

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.modules.sos.SosFlowViewModel
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.AppSheet
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.Sticker
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import com.aleksekhhin.lovence.ui.theme.ssp
import org.koin.androidx.compose.koinViewModel
import java.text.DateFormat
import java.util.Date

/** 24b SOS · Unsent letters — the jar, opened. */
@Composable
fun LettersScreen(flow: SosFlowViewModel, vm: LettersViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val editing by vm.isEditing.collectAsStateWithLifecycle()
    val open by vm.open.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.sos_letters_title), NavLeading.Back, flow::back) {
            AppButton(stringResource(if (editing) R.string.common_done else R.string.common_edit), vm::toggleEdit, variant = ButtonVariant.Tertiary, fullWidth = false)
        }
        Column(Modifier.padding(horizontal = AppSpacing.md).padding(top = AppSpacing.xs), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.sos_letters_h1), style = t.displayL, color = c.text)
            Text(stringResource(R.string.sos_letters_lede), style = t.body, color = c.textMuted)
        }
        Crossfade(state, label = "letters") { st ->
            when (st) {
                LettersState.Loading -> Spacer(Modifier.fillMaxSize())
                LettersState.Empty -> Column(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Sticker(R.drawable.sticker_sos_unsent_jar, 107.sdp)
                    Text(stringResource(R.string.sos_letters_empty), style = t.display30, color = c.text, modifier = Modifier.padding(top = 12.dp))
                }
                is LettersState.Content -> LazyColumn(
                    Modifier.padding(horizontal = AppSpacing.md).padding(top = AppSpacing.md),
                    contentPadding = WindowInsets.navigationBars.asPaddingValues(),
                ) {
                    items(st.letters, key = { it.id }) { l ->
                        Column(Modifier.animateItem()) {
                            Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickableWithHaptics(useDefaultIndication = false) { vm.open.value = l }.padding(vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("“${l.text}”", style = t.yourWordsList, color = c.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(l.createdAt)),
                                        style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted,
                                    )
                                }
                                if (editing) AppButton(stringResource(R.string.common_delete), { vm.delete(l.id) }, variant = ButtonVariant.Tertiary, fullWidth = false)
                                else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.textMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
    open?.let { l ->
        AppSheet(null, { vm.open.value = null }) { Text(l.text, style = t.yourWords.copy(fontSize = 15.ssp, lineHeight = 21.ssp), color = c.text) }
    }
}
