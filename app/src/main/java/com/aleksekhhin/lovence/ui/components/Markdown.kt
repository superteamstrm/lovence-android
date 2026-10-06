package com.aleksekhhin.lovence.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/** The only markdown the content uses: `**bold**`. Everything else is plain text. */
fun boldMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    val parts = text.split("**")
    parts.forEach { part ->
        if (i % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(part) } else append(part)
        i++
    }
}

/** Paragraphs are separated by blank lines; single newlines inside a paragraph are kept. */
fun paragraphs(text: String): List<String> = text.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }
