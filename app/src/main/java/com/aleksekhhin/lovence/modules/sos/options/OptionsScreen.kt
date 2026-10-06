package com.aleksekhhin.lovence.modules.sos.options

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.modules.sos.SosFlowViewModel
import com.aleksekhhin.lovence.navigation.SosRoute
import com.aleksekhhin.lovence.ui.components.ListRow
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.components.RowTone
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** 22 SOS · What now? — pick whatever helps tonight; nothing here gets sent. */
@Composable
fun OptionsScreen(flow: SosFlowViewModel) {
    val c = LovenceTheme.colors
    val t = LovenceTheme.type
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        NavBar(stringResource(R.string.sos_title), NavLeading.Back, flow::back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.md)) {
            Spacer(Modifier.height(AppSpacing.xs))
            Text(stringResource(R.string.sos_options_h1), style = t.displayL, color = c.text)
            Text(stringResource(R.string.sos_options_lede), style = t.body, color = c.textMuted, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.height(AppSpacing.lg))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ListRow(stringResource(R.string.sos_opt_write), { flow.go(SosRoute.Vault) }, subtitle = stringResource(R.string.sos_opt_write_sub), stickerRes = R.drawable.sticker_sos_unsent_jar)
                ListRow(stringResource(R.string.sos_opt_sim), { flow.go(SosRoute.Simulator) }, subtitle = stringResource(R.string.sos_opt_sim_sub), stickerRes = R.drawable.sticker_sos_simulator_hourglass)
                ListRow(stringResource(R.string.sos_opt_reasons), { flow.go(SosRoute.Reasons) }, subtitle = stringResource(R.string.sos_opt_reasons_sub), stickerRes = R.drawable.sticker_sos_reasons_note)
                ListRow(stringResource(R.string.sos_opt_breathe), flow::back, subtitle = stringResource(R.string.sos_opt_breathe_sub), stickerRes = R.drawable.sticker_breathe)
                ListRow(stringResource(R.string.sos_opt_human), flow::openHuman, subtitle = stringResource(R.string.sos_opt_human_sub), stickerRes = R.drawable.sticker_sos_human_phone, tone = RowTone.Sos)
            }
        }
        Text(
            stringResource(R.string.sos_options_footnote), style = t.footnote, color = c.textMuted, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = AppSpacing.md).navigationBarsPadding().padding(bottom = 26.dp),
        )
    }
}
