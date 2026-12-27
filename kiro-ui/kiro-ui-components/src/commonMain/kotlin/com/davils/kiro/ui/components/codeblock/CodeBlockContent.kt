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

package com.davils.kiro.ui.components.codeblock

import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.scrollarea.scrollAreaStyle
import com.davils.kiro.ui.components.scrollarea.sideKeys
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.SelectableContent
import com.davils.kiro.ui.core.focus.focusAnchor

private const val ADDED: String = "+"
private const val REMOVED_POINT: Int = 0x2212

/**
 * Shows the code of a [CodeBlock] in a monospaced font, one line of [code] per row.
 *
 * Long lines scroll horizontally unless [isWrapped] is set, and a line longer than [CodeBlockStyle.rowLength] continues
 * in the next row, which has no number. A long code shows its first [CodeBlockStyle.rowLimit] rows and a button that
 * shows more of them, so that it costs no more than what a person reads; a [CodeBlockCopyButton] always copies all of
 * its value. The content can be focused, which shows the focus ring of
 * the code block, and then the arrows scroll long lines. Its text can be selected; line numbers and the markers of
 * added and removed lines cannot.
 *
 * @param code the code, with lines separated by `\n`; a trailing line break is ignored.
 * @param modifier the modifier of the content.
 * @param isWrapped whether long lines wrap instead of scrolling horizontally.
 * @param isLineNumbered whether a gutter shows the number of each line.
 * @param startLine the number of the first line.
 * @param lineVariants the variants of lines by their number, counted from [startLine]; other lines are
 * [CodeLineVariant.Default].
 * @param highlighter colors each line of the code.
 * @since 1.0.0
 */
@Composable
public fun CodeBlockScope.CodeBlockContent(
    code: String,
    modifier: Modifier = Modifier,
    isWrapped: Boolean = false,
    isLineNumbered: Boolean = false,
    startLine: Int = 1,
    lineVariants: Map<Int, CodeLineVariant> = emptyMap(),
    highlighter: CodeHighlighter = CodeHighlighter.Plain,
) {
    val slots = this as CodeBlockSlots
    val style = slots.style
    val source = remember { MutableInteractionSource() }
    CodeBlockFocus(source)
    var steps by rememberSaveable { mutableIntStateOf(1) }
    val limit = steps.toLong() * style.rowLimit
    val rows = remember(code, highlighter, limit, style.rowLength) {
        codeRowsOf(code = code, highlighter = highlighter, limit = limit, length = style.rowLength)
    }
    val top = style.sectionGap.takeIf { slots.hasHeader } ?: style.padding
    val bottom = style.sectionGap.takeIf { slots.hasFooter } ?: style.padding
    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val viewport = maxWidth.takeIf { constraints.hasBoundedWidth } ?: 0.dp
            val scroll = rememberScrollState()
            val width = remember { mutableIntStateOf(0) }
            val sizing = Modifier
                .horizontalScroll(scroll)
                .widthIn(min = viewport)
                .takeUnless { isWrapped }
                ?: Modifier.fillMaxWidth()
            SelectableContent {
                Column(
                    modifier = Modifier
                        .sideKeys(state = scroll, step = scrollAreaStyle().keyStep)
                        .focusAnchor()
                        .focusable(interactionSource = source)
                        .then(sizing)
                        .onSizeChanged { size -> width.intValue = size.width }
                        .padding(top = top, bottom = bottom),
                ) {
                    rows.shown.forEach { row ->
                        val number = startLine + row.line
                        val variant = lineVariants[number] ?: CodeLineVariant.Default
                        CodeLine(
                            number = number.takeIf { isLineNumbered },
                            row = row,
                            variant = variant,
                            isWrapped = isWrapped,
                            style = style,
                            modifier = Modifier.filled(width, backgroundOf(variant = variant, style = style)),
                        )
                    }
                }
            }
        }
        if (rows.hidden > 0) {
            Button(
                onClick = { steps += 1 },
                modifier = Modifier.padding(start = style.padding, end = style.padding, bottom = bottom),
                style = style.moreStyle,
            ) { Text(text = style.moreLabel(rows.hidden)) }
        }
    }
}

@Composable
private fun CodeLine(
    number: Int?,
    row: CodeRow,
    variant: CodeLineVariant,
    isWrapped: Boolean,
    style: CodeBlockStyle,
    modifier: Modifier,
) {
    val code = style.codeStyle.copy(color = style.content)
    Box(modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = style.padding),
            horizontalArrangement = Arrangement.spacedBy(style.gutterGap),
        ) {
            number?.let { line ->
                val shown = line.toString().takeIf { row.isFirst }
                DisableSelection {
                    BasicText(
                        text = shown.orEmpty(),
                        modifier = Modifier.widthIn(min = style.gutterMinWidth.scaledWithText()),
                        style = code.copy(color = style.muted, textAlign = TextAlign.End),
                    )
                }
            }
            BasicText(text = row.text, style = code, softWrap = isWrapped)
        }
        val sign = markerOf(variant)?.takeIf { row.isFirst }
        sign?.let { marker ->
            DisableSelection {
                BasicText(
                    text = marker,
                    modifier = Modifier.padding(start = style.markerInset),
                    style = code.copy(color = markerColorOf(variant = variant, style = style)),
                )
            }
        }
    }
}

private fun Modifier.filled(width: MutableIntState, color: Color): Modifier {
    if (color == Color.Transparent) return this
    return drawBehind {
        val start = (size.width - width.intValue).takeIf { layoutDirection == LayoutDirection.Rtl } ?: 0f
        drawRect(color = color, topLeft = Offset(x = start, y = 0f), size = size.copy(width = width.intValue.toFloat()))
    }
}

private fun backgroundOf(variant: CodeLineVariant, style: CodeBlockStyle): Color = when (variant) {
    CodeLineVariant.Default -> Color.Transparent
    CodeLineVariant.Added -> style.added
    CodeLineVariant.Removed -> style.removed
    CodeLineVariant.Highlighted -> style.highlighted
}

private fun markerOf(variant: CodeLineVariant): String? = when (variant) {
    CodeLineVariant.Added -> ADDED
    CodeLineVariant.Removed -> Char(REMOVED_POINT).toString()
    CodeLineVariant.Default -> null
    CodeLineVariant.Highlighted -> null
}

private fun markerColorOf(variant: CodeLineVariant, style: CodeBlockStyle): Color {
    if (variant == CodeLineVariant.Removed) return style.removedMarker
    return style.muted
}
