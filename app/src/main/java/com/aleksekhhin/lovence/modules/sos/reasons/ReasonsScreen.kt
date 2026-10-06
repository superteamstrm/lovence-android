package com.aleksekhhin.lovence.modules.sos.reasons

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.modules.sos.SosFlowViewModel
import com.aleksekhhin.lovence.modules.sos.views.AddReasonSheet
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.Sticker
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import org.koin.androidx.compose.koinViewModel
import java.text.DateFormat
import java.util.Date

/** 26 SOS · Why it ended — your own words, dated. Empty on first visit invites the first reason. */
@Composable
fun ReasonsScreen(flow: SosFlowViewModel, vm: ReasonsViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val adding by vm.adding.collectAsStateWithLifecycle()
    val text by vm.text.collectAsStateWithLifecycle()
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize()) {
            NavBar(stringResource(R.string.sos_reasons_title), NavLeading.Back, flow::back)
            Crossfade(state, label = "reasons", modifier = Modifier.weight(1f)) { st ->
                when (st) {
                    ReasonsState.Loading -> Spacer(Modifier.fillMaxSize())
                    ReasonsState.Empty -> Column(
                        Modifier.fillMaxWidth().padding(horizontal = AppSpacing.xl).padding(top = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Sticker(R.drawable.sticker_sos_reasons_note, 107.sdp)
                        Text(stringResource(R.string.sos_reasons_empty_h1), style = t.display30, color = c.text, textAlign = TextAlign.Center)
                        Text(stringResource(R.string.sos_reasons_empty_lede), style = t.body, color = c.textMuted, textAlign = TextAlign.Center)
                    }
                    is ReasonsState.Content -> LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = AppSpacing.md, end = AppSpacing.md, top = 4.dp, bottom = 130.dp),
                    ) {
                        item {
                            Column(Modifier.fillMaxWidth().padding(bottom = AppSpacing.md), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Sticker(R.drawable.sticker_sos_reasons_note, 73.sdp)
                                Text(stringResource(R.string.sos_reasons_h1), style = t.displayL, color = c.text, textAlign = TextAlign.Center)
                                Text(stringResource(R.string.sos_reasons_lede), style = t.body, color = c.textMuted, textAlign = TextAlign.Center)
                            }
                        }
                        items(st.reasons, key = { it.id }) { r ->
                            Column(Modifier.animateItem()) {
                                Box(Modifier.fillMaxWidth().height(AppSpacing.hairline).background(c.divider))
                                Column(Modifier.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("“${r.text}”", style = t.yourWordsList, color = c.text)
                                    Text(
                                        stringResource(R.string.sos_reasons_written, DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(r.createdAt))),
                                        style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted,
                                    )
                                }
                            }
                        }
                        item {
                            val dash = c.paperEdge
                            Box(
                                Modifier.padding(top = 12.dp).fillMaxWidth().height(48.dp)
                                    .drawBehind { drawRoundRect(dash, cornerRadius = CornerRadius(18.dp.toPx()), style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))) }
                                    .clip(AppShapes.md).clickableWithHaptics(onClick = vm::openAdd),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(stringResource(R.string.sos_reasons_add_more), style = t.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.accentText)
                            }
                        }
                    }
                }
            }
        }
        BottomDock {
            if (state is ReasonsState.Empty) AppButton(stringResource(R.string.sos_reasons_add_first), vm::openAdd)
            else AppButton(stringResource(R.string.sos_reasons_leave), flow::leaveFromReasons)
        }
    }
    if (adding) AddReasonSheet(text, { vm.text.value = it }, vm::cancelAdd, vm::save)
}
