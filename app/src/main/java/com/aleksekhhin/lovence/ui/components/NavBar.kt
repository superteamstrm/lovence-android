package com.aleksekhhin.lovence.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.R
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

enum class NavLeading { Back, Close, None }

/** 44 dp bar: leading icon, centred headline, trailing slot. */
@Composable
fun NavBar(
    title: String,
    leading: NavLeading,
    onLeading: () -> Unit = {},
    modifier: Modifier = Modifier,
    trailing: @Composable BoxScope.() -> Unit = {},
) {
    val c = LovenceTheme.colors
    Row(modifier.fillMaxWidth().height(44.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            // Figma puts the glyph on a 44 dp paper disc; iOS leaves it bare, and the user chose Figma here.
            // `paper` rather than a literal white so the disc still reads on the dark theme's background.
            // The glyph is a chevron, as on iOS (`chevron.left`) — Material's ArrowBack was the odd one out.
            if (leading != NavLeading.None) Box(
                Modifier.size(44.dp).clip(CircleShape).background(c.paper).clickableWithHaptics(onClick = onLeading),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (leading == NavLeading.Back) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.Default.Close,
                    contentDescription = stringResource(if (leading == NavLeading.Back) R.string.common_back else R.string.common_close),
                    tint = c.text,
                    modifier = Modifier.size(if (leading == NavLeading.Back) 26.dp else 22.dp),
                )
            }
        }
        Text(title, style = LovenceTheme.type.headline, color = c.text, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Box(Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp), contentAlignment = Alignment.Center, content = trailing)
    }
}
