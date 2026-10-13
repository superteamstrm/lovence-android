package com.aleksekhhin.lovence.modules.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Text
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.navigation.NavigationManager
import com.aleksekhhin.lovence.ui.components.AppSwitch
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SectionHeader
import com.aleksekhhin.lovence.ui.components.SettingsRow
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.Tail
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import org.koin.compose.koinInject

/** 20 Notifications — quiet hours on by default, one push a day, offers opt-in. Toggles persist; NudgeWorker reads them each run. Times are fixed for v1. */
@Composable
fun NotificationsScreen(nav: NavigationManager = koinInject(), prefs: com.aleksekhhin.lovence.data.PreferencesRepository = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val quiet = rememberSaveable { mutableStateOf(prefs.notificationFlag("quiet", true)) }
    val from = rememberSaveable { mutableStateOf(prefs.quietFrom()) }
    val until = rememberSaveable { mutableStateOf(prefs.quietUntil()) }
    val picking = rememberSaveable { mutableStateOf(0) }   // 0 none, 1 from, 2 until
    fun hh(h: Int) = "%02d:00".format(h)
    val toggles = listOf(R.string.ntf_task to R.string.ntf_task_sub, R.string.ntf_checkin to R.string.ntf_checkin_sub, R.string.ntf_milestones to R.string.ntf_milestones_sub, R.string.ntf_coach to R.string.ntf_coach_sub, R.string.ntf_offers to R.string.ntf_offers_sub)
    val icons = listOf(Icons.Default.CheckCircleOutline, Icons.Default.FavoriteBorder, Icons.Default.WorkspacePremium, Icons.Default.ChatBubbleOutline, Icons.Default.LocalOffer)
    val keys = listOf("task", "checkin", "milestones", "coach", "offers")
    val states = toggles.indices.map { i -> rememberSaveable { mutableStateOf(prefs.notificationFlag(keys[i], i != 4)) } }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun set(i: Int, v: Boolean) {
        states[i].value = v; prefs.setNotificationFlag(keys[i], v)
        if (v && android.os.Build.VERSION.SDK_INT >= 33) askPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
    }
    fun setQuiet(v: Boolean) { quiet.value = v; prefs.setNotificationFlag("quiet", v) }
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.notifications_title), NavLeading.Back, nav::goBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
            PageHeader(stringResource(R.string.ntf_h1), stringResource(R.string.ntf_lede))
            Column {
                SectionHeader(stringResource(R.string.ntf_quiet_hours))
                SurfaceCard(padding = false) {
                    SettingsRow(stringResource(R.string.ntf_quiet_hours), Icons.Default.NightsStay, { setQuiet(!quiet.value) }, subtitle = stringResource(R.string.ntf_quiet_sub), chevron = false, first = true, trailing = { AppSwitch(quiet.value, { setQuiet(it) }) })
                    SettingsRow(stringResource(R.string.ntf_from), Icons.Default.Schedule, { picking.value = 1 }, chevron = false, trailing = { TimeChip(hh(from.value)) })
                    SettingsRow(stringResource(R.string.ntf_until), Icons.Default.Schedule, { picking.value = 2 }, chevron = false, trailing = { TimeChip(hh(until.value)) })
                }
                Text(stringResource(R.string.ntf_quiet_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(top = 8.dp))
            }
            Column {
                SectionHeader(stringResource(R.string.ntf_what_you_get))
                SurfaceCard(padding = false) {
                    toggles.forEachIndexed { i, (title, sub) ->
                        SettingsRow(stringResource(title), icons[i], { set(i, !states[i].value) }, subtitle = stringResource(sub), chevron = false, first = i == 0, trailing = { AppSwitch(states[i].value, { set(i, it) }) })
                    }
                }
                Text(stringResource(R.string.ntf_cap_note), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted, modifier = Modifier.padding(top = 8.dp))
            }
            Tail(stringResource(R.string.ntf_tail))
            Spacer(Modifier.navigationBarsPadding().height(AppSpacing.lg))
        }
    }
    if (picking.value > 0) com.aleksekhhin.lovence.ui.components.AppSheet(stringResource(if (picking.value == 1) R.string.ntf_from else R.string.ntf_until), { picking.value = 0 }) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            (0..23).forEach { h ->
                val sel = if (picking.value == 1) from.value == h else until.value == h
                com.aleksekhhin.lovence.ui.components.OptionRow(hh(h), sel, { if (picking.value == 1) from.value = h else until.value = h; prefs.setQuietHours(from.value, until.value); picking.value = 0 })
            }
        }
    }
}

@Composable
private fun TimeChip(text: String) {
    val c = LovenceTheme.colors
    Box(Modifier.background(c.surface2, AppShapes.paper).padding(horizontal = 12.dp, vertical = 9.dp)) {
        Text(text, style = LovenceTheme.type.subhead.copy(fontWeight = FontWeight.SemiBold), color = c.text)
    }
}
