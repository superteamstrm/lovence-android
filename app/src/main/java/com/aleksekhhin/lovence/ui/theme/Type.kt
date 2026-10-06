package com.aleksekhhin.lovence.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.aleksekhhin.lovence.R

private fun variable(res: Int, weight: FontWeight, style: FontStyle = FontStyle.Normal) =
    Font(resId = res, weight = weight, style = style, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

/** Display serif (headings, the user's own words in italic). Web stand-in was Playfair Display; native keeps it. */
val Playfair = FontFamily(
    variable(R.font.playfair_display, FontWeight.Medium),
    variable(R.font.playfair_display, FontWeight.SemiBold),
    variable(R.font.playfair_display, FontWeight.Bold),
    variable(R.font.playfair_display_italic, FontWeight.Medium, FontStyle.Italic),
)

/** Text face (SF Pro on iOS). */
val Inter = FontFamily(
    variable(R.font.inter, FontWeight.Normal),
    variable(R.font.inter, FontWeight.Medium),
    variable(R.font.inter, FontWeight.SemiBold),
    variable(R.font.inter, FontWeight.Bold),
)

@Immutable
data class LovenceType(
    val displayXL: TextStyle, val displayL: TextStyle, val displayM: TextStyle, val display30: TextStyle,
    val yourWords: TextStyle, val yourWordsList: TextStyle,
    val title2: TextStyle, val headline: TextStyle, val body: TextStyle, val callout: TextStyle,
    val subhead: TextStyle, val footnote: TextStyle, val caption: TextStyle,
)

private fun style(f: FontFamily, w: FontWeight, size: TextUnit, line: TextUnit, fs: FontStyle = FontStyle.Normal) =
    TextStyle(fontFamily = f, fontWeight = w, fontSize = size, lineHeight = line, fontStyle = fs)

/** Prototype px × 300/393, every style with its own leading. Caption floors at 10/13 (nothing under 12 px on 393). */
val lovenceType: LovenceType
    @Composable get() = LovenceType(
        displayXL = style(Playfair, FontWeight.SemiBold, 31.ssp, 35.ssp),
        displayL = style(Playfair, FontWeight.SemiBold, 24.ssp, 29.ssp),
        displayM = style(Playfair, FontWeight.SemiBold, 18.ssp, 23.ssp),
        display30 = style(Playfair, FontWeight.SemiBold, 23.ssp, 27.ssp),
        yourWords = style(Playfair, FontWeight.Medium, 13.ssp, 18.ssp, FontStyle.Italic),
        yourWordsList = style(Playfair, FontWeight.Medium, 15.ssp, 19.ssp, FontStyle.Italic),
        title2 = style(Inter, FontWeight.Bold, 17.ssp, 21.ssp),
        headline = style(Inter, FontWeight.SemiBold, 13.ssp, 17.ssp),
        body = style(Inter, FontWeight.Normal, 13.ssp, 17.ssp),
        callout = style(Inter, FontWeight.Normal, 12.ssp, 16.ssp),
        subhead = style(Inter, FontWeight.Medium, 11.ssp, 15.ssp),
        footnote = style(Inter, FontWeight.Normal, 10.ssp, 14.ssp),
        caption = style(Inter, FontWeight.Medium, 10.ssp, 13.ssp),
    )

val LocalLovenceType = staticCompositionLocalOf<LovenceType> { error("LovenceType is provided by LovenceTheme") }
