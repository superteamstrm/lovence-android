package com.aleksekhhin.lovence.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.AppSpacing
import com.aleksekhhin.lovence.ui.theme.LovenceTheme
import com.aleksekhhin.lovence.ui.theme.ssp

/** home-compact.css `.h-section` 20/26 serif. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, style = LovenceTheme.type.displayM.copy(fontSize = 15.ssp, lineHeight = 20.ssp), color = LovenceTheme.colors.text, modifier = modifier)

/** `.group-hdr`: serif title left, optional text link right, 10 px below. */
@Composable
fun SectionHeader(
    title: String,
    link: String? = null,
    onLink: () -> Unit = {},
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    // FlowRow for the same reason as `Tail`: a long title and a long trailing label cannot both fit
    // on one line in every language, and in a Row one of them gets squeezed to a few dp wide.
    FlowRow(
        modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        SectionTitle(title)
        if (link != null) TextLink(link, onLink)
        trailing()
    }
}

/** The muted label some section headers carry on the right ("1 of 7 days", "from onboarding"). */
@Composable
fun SectionNote(text: String) {
    Text(
        text,
        style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.Medium),
        color = LovenceTheme.colors.textMuted,
    )
}

/**
 * `.link`: accent text, 44 dp hit area, chevron.
 *
 * The chevron is on by default and is drawn, not written. It used to be three different things:
 * this icon at two call sites, a literal `›` inside fifteen translatable strings, and nothing
 * anywhere else. A `›` in a string is lost the moment a translator retypes the line, and it points
 * the wrong way in Arabic, Hebrew, Farsi and Urdu — `AutoMirrored` flips the icon instead.
 * Figma puts a chevron on every link it draws, actions included ("Close ›", "Skip ›", "Sign out ›"),
 * which is why the default is `true` rather than opt-in.
 */
@Composable
fun TextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, chevron: Boolean = true, small: Boolean = false) {
    val c = LovenceTheme.colors
    Row(
        modifier.heightIn(min = AppSpacing.hit).clip(AppShapes.sm).clickableWithHaptics(useDefaultIndication = false, onClick = onClick).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(text, style = (if (small) LovenceTheme.type.footnote else LovenceTheme.type.subhead).copy(fontWeight = FontWeight.SemiBold), color = c.accentText)
        // Material's own 24 dp box dwarfs a 13 sp label; the glyph has to read as part of the word.
        if (chevron) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.accentText, modifier = Modifier.size(if (small) 16.dp else 20.dp))
    }
}

/** `.card` with border + card shadow; `.card.sage` / `.card.blush` have a tinted border and no shadow. */
enum class SurfaceKind { Paper, Sage, Blush }

@Composable
fun SurfaceCard(modifier: Modifier = Modifier, kind: SurfaceKind = SurfaceKind.Paper, padding: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val c = LovenceTheme.colors
    val bg = when (kind) { SurfaceKind.Paper -> c.surface; SurfaceKind.Sage -> c.sageSoft; SurfaceKind.Blush -> c.tint }
    val border = when (kind) { SurfaceKind.Paper -> c.divider; SurfaceKind.Sage -> Color(0xFFDDD9CA); SurfaceKind.Blush -> Color(0xFFE4D3C4) }
    Column(
        modifier
            .then(if (kind == SurfaceKind.Paper) Modifier.shadow(6.dp, AppShapes.lg, ambientColor = c.text.copy(.05f), spotColor = c.text.copy(.05f)) else Modifier)
            .background(bg, AppShapes.lg).border(1.dp, if (c.isDark) c.divider else border, AppShapes.lg).clip(AppShapes.lg)
            .then(if (padding) Modifier.padding(14.dp) else Modifier),
        content = content,
    )
}

/**
 * `.tag`: 13/18 semibold pill; blush and sage variants.
 *
 * [SageAction] is the denser sage Figma puts on the chip that names what to do now — "Tonight",
 * "Next step", the Roadmap tools — as against [Sage] for a state already reached ("Done today",
 * "Finished"). Figma draws it #D6DBCA, which is in no token; `sageStrong` (#D2D3BC) is within
 * 4/8/14 of it and is a real token, so it is reused rather than a fourth sage invented.
 */
enum class TagTone { Neutral, Blush, Sage, SageAction }

@Composable
fun Tag(text: String, tone: TagTone = TagTone.Neutral, modifier: Modifier = Modifier, strike: Boolean = false, onClick: (() -> Unit)? = null) {
    val c = LovenceTheme.colors
    val (bg, fg) = when (tone) {
        TagTone.Neutral -> c.surface2 to c.text2
        TagTone.Blush -> c.tint to c.accentText
        TagTone.Sage -> c.sageSoft to c.sageText
        TagTone.SageAction -> c.sageStrong to c.sageText
    }
    Box(
        modifier.background(bg, AppShapes.pill).clip(AppShapes.pill)
            .then(if (onClick != null) Modifier.clickableWithHaptics(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text, style = LovenceTheme.type.footnote.copy(fontWeight = FontWeight.SemiBold, textDecoration = if (strike) androidx.compose.ui.text.style.TextDecoration.LineThrough else null),
            color = if (strike) c.textMuted else fg,
        )
    }
}

/** `.tail`: closing line of a tab page, optional sprig or link on the right. */
@Composable
fun Tail(text: String, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    // FlowRow, not Row: the trailing links are measured before a weighted text, so in locales
    // where they are long (de: Datenschutz · Nutzungsbedingungen · Rückerstattungen) they took the
    // whole width and the line was left one character wide. Here they drop to the next line instead.
    FlowRow(
        modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = LovenceTheme.type.subhead.copy(fontWeight = FontWeight.Normal), color = LovenceTheme.colors.textMuted)
        trailing()
    }
}
