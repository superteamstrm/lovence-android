package com.aleksekhhin.lovence.modules.safety

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.PageHeader
import com.aleksekhhin.lovence.ui.components.SettingsRow
import com.aleksekhhin.lovence.ui.components.SurfaceCard
import com.aleksekhhin.lovence.ui.components.TextLink
import com.aleksekhhin.lovence.ui.components.clickableWithHaptics
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.sdp
import org.koin.compose.koinInject

/** 27 Safety — lines for the device's country (7 countries, iOS parity), a chooser, the worldwide directory elsewhere; quick exit; never paywalled. */
@Composable
fun SafetyScreen(nav: NavigationManager = koinInject()) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    val ctx = LocalContext.current
    fun open(uri: String) { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri))) } }
    var countryCode by rememberSaveable { mutableStateOf(com.aleksekhhin.lovence.domain.safety.SafetyLines.forDevice()?.code) }
    var chooser by rememberSaveable { mutableStateOf(false) }
    val friendDraft = stringResource(R.string.safety_friend_draft)
    Box(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            NavBar(stringResource(R.string.safety_title), NavLeading.Close, nav::goBack) { TextLink(stringResource(R.string.safety_quick_exit), nav::popToShell, small = true) }
            Column(Modifier.padding(horizontal = AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.section)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Image(painterResource(R.drawable.sticker_sos_human_phone), null, Modifier.size(73.sdp))
                    PageHeader(stringResource(R.string.safety_h1), stringResource(R.string.safety_lede), center = true)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val country = com.aleksekhhin.lovence.domain.safety.SafetyLines.byCode(countryCode)
                    Eyebrow(if (country != null) stringResource(R.string.safety_right_now, country.name) else stringResource(R.string.safety_right_now_anywhere))
                    if (country != null) {
                        country.lines.forEach { line ->
                            LineCard(line.name, stringResource(line.detailRes), stringResource(if (line.isText) R.string.safety_text else R.string.safety_call), if (line.primary) ButtonVariant.Sos else ButtonVariant.Secondary) { open(line.uri) }
                        }
                        Text(stringResource(R.string.safety_danger, country.emergencyNumber), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    } else {
                        LineCard(stringResource(R.string.safety_directory), stringResource(R.string.safety_directory_sub), stringResource(R.string.safety_open), ButtonVariant.Sos) { open(com.aleksekhhin.lovence.domain.safety.SafetyLines.DIRECTORY_URL) }
                        Text(stringResource(R.string.safety_danger_local), style = t.footnote.copy(fontWeight = FontWeight.Medium), color = c.textMuted)
                    }
                    TextLink(stringResource(R.string.safety_change_country), { chooser = true }, small = true)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Eyebrow(stringResource(R.string.safety_someone))
                    SurfaceCard(padding = false) {
                        SettingsRow(stringResource(R.string.safety_text_friend), Icons.Default.People, { open("sms:?body=" + Uri.encode(friendDraft)) }, subtitle = stringResource(R.string.safety_text_friend_sub), first = true)
                        SettingsRow(stringResource(R.string.safety_therapist), Icons.Default.MedicalServices, { open(com.aleksekhhin.lovence.domain.safety.SafetyLines.THERAPIST_URL) }, subtitle = stringResource(R.string.safety_therapist_sub))
                    }
                }
                DockSpacer(2)
            }
        }
        BottomDock {
            AppButton(stringResource(R.string.safety_breathe), { nav.navigate(Route.Breathe) }, variant = ButtonVariant.Secondary)
            AppButton(stringResource(R.string.common_leave_quietly), nav::popToShell, variant = ButtonVariant.Quiet)
        }
        if (chooser) com.aleksekhhin.lovence.ui.components.AppSheet(stringResource(R.string.safety_choose_country), { chooser = false }) {
            com.aleksekhhin.lovence.domain.safety.SafetyLines.all.forEach { co -> com.aleksekhhin.lovence.ui.components.OptionRow(co.name, countryCode == co.code, { countryCode = co.code; chooser = false }) }
            com.aleksekhhin.lovence.ui.components.OptionRow(stringResource(R.string.safety_other_country), countryCode == null, { countryCode = null; chooser = false })
        }
    }
}

@Composable
private fun LineCard(title: String, sub: String, action: String, variant: ButtonVariant, onClick: () -> Unit) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    SurfaceCard {
        Row(Modifier.fillMaxWidth().clickableWithHaptics(useDefaultIndication = false, onClick = onClick), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(title, style = t.callout.copy(fontWeight = FontWeight.SemiBold), color = c.text)
                Text(sub, style = t.subhead.copy(fontWeight = FontWeight.Normal), color = c.textMuted, modifier = Modifier.padding(top = 2.dp))
            }
            AppButton(action, onClick, variant = variant, fullWidth = false, height = 44.dp)
        }
    }
}
