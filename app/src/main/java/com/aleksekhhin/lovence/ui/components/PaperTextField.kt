package com.aleksekhhin.lovence.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.aleksekhhin.lovence.ui.theme.AppMotion
import com.aleksekhhin.lovence.ui.theme.AppShapes
import com.aleksekhhin.lovence.ui.theme.LovenceTheme

/** The Unsent sheet: paper fill, ruled lines every line-height, edge → accent ring on focus, clay caret, 4→8 lines. */
@Composable
fun PaperTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    minLines: Int = 4,
    maxLines: Int = 8,
    focusRequester: FocusRequester = remember { FocusRequester() },
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
) {
    val c = LovenceTheme.colors
    val style = LovenceTheme.type.body
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val edge by animateColorAsState(if (focused) c.accentWarm else c.paperEdge, AppMotion.fast(), label = "paperEdge")
    val density = LocalDensity.current
    val lineHeightPx = with(density) { style.lineHeight.toPx() }
    val padTop = 14.dp
    val padTopPx = with(density) { padTop.toPx() }
    val rule = c.paperRule
    Box(
        modifier.fillMaxWidth()
            .background(c.paper, AppShapes.paper)
            .border(if (focused) 2.dp else 1.dp, edge, AppShapes.paper)
            .drawBehind {
                var y = padTopPx + lineHeightPx - 1f
                while (y < size.height - padTopPx) { drawLine(rule, Offset(0f, y), Offset(size.width, y), 1f); y += lineHeightPx }
            }
            .padding(horizontal = 16.dp, vertical = padTop)
            .semantics { contentDescription = label },
    ) {
        if (value.text.isEmpty()) Text(placeholder, style = style, color = c.textMuted)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = style.copy(color = c.text),
            cursorBrush = SolidColor(c.accent),
            interactionSource = source,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
        )
    }
}

fun String.asValueAtEnd() = TextFieldValue(this, TextRange(length))
