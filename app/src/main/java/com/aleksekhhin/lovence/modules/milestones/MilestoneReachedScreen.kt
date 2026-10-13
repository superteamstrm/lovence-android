package com.aleksekhhin.lovence.modules.milestones

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.ui.components.AppButton
import com.aleksekhhin.lovence.ui.components.BottomDock
import com.aleksekhhin.lovence.ui.components.ButtonVariant
import com.aleksekhhin.lovence.ui.components.DockSpacer
import com.aleksekhhin.lovence.ui.components.Eyebrow
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.SurfaceKind
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import org.koin.compose.koinInject

/** 18 Milestone reached — badge settles in (320 ms ease-out), the milestone copy, the coach's honest recap. */
@Composable
fun MilestoneReachedScreen(tier: Int, nav: NavigationManager = koinInject(), vm: com.aleksekhhin.lovence.modules.nocontact.NoContactViewModel = org.koin.androidx.compose.koinViewModel()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val nc by vm.state.collectAsStateWithLifecycle()
    val nextM = MILESTONES.firstOrNull { it.days > (nc?.freeTotal ?: 0) }
    val m = MILESTONES.firstOrNull { it.tier == tier } ?: MILESTONES[2]
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val shareLine = androidx.compose.ui.res.pluralStringResource(R.plurals.milestone_share_line, m.days, m.days)
    val scale = remember { Animatable(0.92f) }
    LaunchedEffect(Unit) { scale.animateTo(1f, tween(AppMotion.SLOW, easing = AppMotion.outQuart)) }
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
            NavBar("", NavLeading.None) { TextLink(stringResource(R.string.common_close), nav::goBack, small = true) }
            Column(Modifier.padding(top = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Image(painterResource(m.badge), null, Modifier.size(122.sdp).graphicsLayer { scaleX = scale.value; scaleY = scale.value })
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Eyebrow(androidx.compose.ui.res.pluralStringResource(R.plurals.milestone_contact_free_days, m.days, m.days), accent = true)
                    Text("${milestoneName(m)}.", style = t.displayL, color = c.text, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.milestone_reached_lede, milestoneCopy(m)), style = t.callout, color = c.text2, textAlign = TextAlign.Center)
                }
            }
            SurfaceCard(kind = SurfaceKind.Sage) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.milestone_since_day1).uppercase(), style = t.footnote.copy(fontWeight = FontWeight.SemiBold), color = c.sageText)
                    Text(stringResource(R.string.milestone_recap_counts, nc?.urgesHeldTotal ?: 0, nc?.contactsTotal ?: 0), style = t.callout, color = c.text2)
                }
            }
            if (nextM != null) Text(stringResource(R.string.milestone_next_line, milestoneName(nextM), androidx.compose.ui.res.pluralStringResource(R.plurals.milestone_days, nextM.days - (nc?.freeTotal ?: 0), nextM.days - (nc?.freeTotal ?: 0))), style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted, textAlign = TextAlign.Center)
            DockSpacer(2)
        }
        BottomDock {
            AppButton(stringResource(R.string.milestone_keep_going), nav::goBack)
            AppButton(stringResource(R.string.milestone_share), { com.aleksekhhin.lovence.modules.journal.shareText(ctx, shareLine) }, variant = ButtonVariant.Quiet, icon = Icons.Default.Share)
        }
    }
}
