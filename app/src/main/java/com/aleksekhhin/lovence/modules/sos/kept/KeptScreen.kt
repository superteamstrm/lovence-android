package com.aleksekhhin.lovence.modules.sos.kept

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.domain.sos.UnsentLettersRepository
import com.aleksekhhin.lovence.domain.stats.SosStats
import com.aleksekhhin.lovence.domain.stats.SosStatsRepository
import com.aleksekhhin.lovence.modules.sos.SosFlowViewModel
import com.aleksekhhin.lovence.modules.sos.views.KeptHero
import com.aleksekhhin.lovence.navigation.SosRoute
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.StatPair
import com.aleksekhhin.lovence.ui.components.Sticker
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import org.koin.compose.koinInject

/** 24 SOS · Kept — "Good. Now don't send it." The end of the flow; the two numbers are real. */
@Composable
fun KeptScreen(
    flow: SosFlowViewModel,
    fromReasons: Boolean,
    stats: SosStatsRepository = koinInject(),
    letters: UnsentLettersRepository = koinInject(),
) {
    val s by flow.state.collectAsStateWithLifecycle()
    val st by stats.stats.collectAsStateWithLifecycle(SosStats(0, 0))
    val all by letters.letters.collectAsStateWithLifecycle(emptyList())
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    BackHandler { flow.leave() }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            NavBar("", NavLeading.None) {
                Box(Modifier.size(44.dp).clip(CircleShape).clickableWithHaptics(onClick = flow::leave), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Close, stringResource(R.string.common_close), tint = c.text, modifier = Modifier.size(20.dp))
                }
            }
            Column(
                Modifier.padding(horizontal = AppSpacing.md).padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (!fromReasons) KeptHero(s.lastKeptText) else Sticker(R.drawable.sticker_sos_reasons_note, 114.sdp, Modifier.padding(top = 20.dp))
                Text(stringResource(R.string.sos_kept_h1), style = t.display30, color = c.text, textAlign = TextAlign.Center)
                Text(stringResource(R.string.sos_kept_body), style = t.body, color = c.text2, textAlign = TextAlign.Center)
                StatPair(
                    st.urgesHeldThisWeek.toString() to pluralStringResource(R.plurals.sos_kept_urges, st.urgesHeldThisWeek),
                    st.daysOfNoContact.toString() to pluralStringResource(R.plurals.sos_kept_days, st.daysOfNoContact),
                )
                if (!fromReasons) TextLink(stringResource(R.string.sos_kept_saved_link, all.size), { flow.go(SosRoute.Letters) })
            }
            DockSpacer(2)
        }
        BottomDock {
            AppButton(stringResource(R.string.sos_kept_done), flow::leave)
            AppButton(stringResource(if (fromReasons) R.string.sos_kept_write_instead else R.string.sos_kept_write_another), { flow.go(SosRoute.Vault) }, variant = ButtonVariant.Tertiary)
        }
    }
}
