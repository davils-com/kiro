/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.code.terminal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.davils.kiro.ui.core.Theme

internal fun annotatedOf(spans: List<AnsiSpan>, style: TerminalStyle): AnnotatedString = buildAnnotatedString {
    spans.forEach { span ->
        withStyle(spanStyleOf(format = span.format, style = style)) { append(span.text) }
    }
}

internal fun spanStyleOf(format: AnsiFormat, style: TerminalStyle): SpanStyle {
    val palette = style.palette
    val dim = style.dimColor.takeIf { format.isDim } ?: Color.Unspecified
    return SpanStyle(
        color = format.foreground?.let(palette.colors::get) ?: dim,
        background = format.background?.let(palette.backgrounds::get) ?: Color.Unspecified,
        fontWeight = FontWeight.Bold.takeIf { format.isBold },
        fontStyle = FontStyle.Italic.takeIf { format.isItalic },
        textDecoration = TextDecoration.Underline.takeIf { format.isUnderlined },
    )
}

internal fun defaultAnsiPalette(theme: Theme): AnsiPalette {
    val colors = theme.colors
    colors.terminal?.let { named -> return AnsiPalette(colors = named.ansi, backgrounds = named.ansi) }
    val status = colors.status
    val content = colors.content
    val normal = listOf(
        content.strong,
        status.critical.content,
        status.success.content,
        status.warning.content,
        status.info.content,
        colors.accent.content,
        status.info.content,
        content.default,
    )
    val bright = listOf(content.subtle) + normal.subList(fromIndex = 1, toIndex = normal.lastIndex) + content.strong
    val soft = listOf(
        colors.fill.pressed,
        status.critical.soft,
        status.success.soft,
        status.warning.soft,
        status.info.soft,
        colors.accent.soft,
        status.info.soft,
        colors.fill.soft,
    )
    return AnsiPalette(colors = normal + bright, backgrounds = soft + soft)
}
