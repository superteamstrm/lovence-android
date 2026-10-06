package com.aleksekhhin.lovence.modules.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.aleksekhhin.lovence.ui.components.NavBar
import com.aleksekhhin.lovence.ui.components.NavLeading
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** Titled shell for screens whose content arrives in a later part. */
@Composable
fun PlaceholderScreen(titleRes: Int, lineRes: Int, leading: NavLeading = NavLeading.None, onLeading: () -> Unit = {}) {
    val c = LovenceTheme.colors
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding()) {
        if (leading != NavLeading.None) NavBar(stringResource(titleRes), leading, onLeading)
        Column(Modifier.padding(horizontal = AppSpacing.md)) {
            Spacer(Modifier.height(AppSpacing.section))
            Text(stringResource(titleRes), style = LovenceTheme.type.displayL, color = c.text)
            Text(stringResource(lineRes), style = LovenceTheme.type.body, color = c.textMuted, modifier = Modifier.padding(top = AppSpacing.xs))
        }
    }
}
