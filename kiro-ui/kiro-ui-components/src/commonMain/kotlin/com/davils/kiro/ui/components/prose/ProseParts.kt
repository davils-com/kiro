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

package com.davils.kiro.ui.components.prose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.separator.SeparatorStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText

/**
 * A heading of a [Prose], which a screen reader announces as a heading.
 *
 * @param text the text of the heading.
 * @param modifier the modifier of the heading.
 * @param level the level of the heading, from `1` for the title to `4`.
 * @throws IllegalArgumentException if [level] is not between `1` and `4`.
 * @since 1.0.0
 */
@Composable
public fun ProseScope.Heading(text: String, modifier: Modifier = Modifier, level: Int = 1) {
    val styles = listOf(style.heading1Style, style.heading2Style, style.heading3Style, style.heading4Style)
    val textStyle = requireNotNull(styles.getOrNull(level - 1)) { "No prose heading of the level $level." }
    val marked = Modifier
        .layoutId(HeadingMark)
        .semantics { heading() }
    Text(text = text, modifier = modifier.then(marked), style = textStyle, color = style.headingColor)
}

/**
 * A paragraph of plain text in a [Prose].
 *
 * @param text the text of the paragraph.
 * @param modifier the modifier of the paragraph.
 * @since 1.0.0
 */
@Composable
public fun ProseScope.Paragraph(text: String, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier, style = style.paragraphStyle, color = style.contentColor)
}

/**
 * A paragraph of a [Prose] whose text has strong parts, code or links.
 *
 * @param modifier the modifier of the paragraph.
 * @param content the text of the paragraph, declared piece by piece.
 * @since 1.0.0
 */
@Composable
public fun ProseScope.Paragraph(modifier: Modifier = Modifier, content: ProseTextScope.() -> Unit) {
    ProseText(
        style = style,
        textStyle = style.paragraphStyle,
        color = style.contentColor,
        modifier = modifier,
        content = content,
    )
}

/**
 * A list of a [Prose] whose items are marked by a bullet.
 *
 * @param modifier the modifier of the list.
 * @param content the items, declared in the scope with [ProseListScope.item].
 * @since 1.0.0
 */
@Composable
public fun ProseScope.BulletList(modifier: Modifier = Modifier, content: ProseListScope.() -> Unit) {
    val look = style
    ProseList(style = look, modifier = modifier, content = content) { _ ->
        Box(
            modifier = Modifier
                .size(look.bulletSize.scaledWithText())
                .surface(shape = look.bulletShape, color = look.markerColor),
        )
    }
}

/**
 * A list of a [Prose] whose items are numbered from one.
 *
 * @param modifier the modifier of the list.
 * @param content the items, declared in the scope with [ProseListScope.item].
 * @since 1.0.0
 */
@Composable
public fun ProseScope.NumberedList(modifier: Modifier = Modifier, content: ProseListScope.() -> Unit) {
    val look = style
    ProseList(style = look, modifier = modifier, content = content) { index ->
        Text(text = look.number(index + 1), style = look.paragraphStyle, color = look.markerColor)
    }
}

/**
 * A block quote of plain text in a [Prose], set off by a bar at its start.
 *
 * @param text the quoted text.
 * @param modifier the modifier of the block quote.
 * @since 1.0.0
 */
@Composable
public fun ProseScope.Quote(text: String, modifier: Modifier = Modifier) {
    Quote(modifier = modifier) { text(text) }
}

/**
 * A block quote of a [Prose] whose text has strong parts, code or links.
 *
 * @param modifier the modifier of the block quote.
 * @param content the quoted text, declared piece by piece.
 * @since 1.0.0
 */
@Composable
public fun ProseScope.Quote(modifier: Modifier = Modifier, content: ProseTextScope.() -> Unit) {
    val look = style
    val bar = Modifier.drawBehind {
        val width = look.quoteBarWidth.toPx()
        val left = (size.width - width).takeIf { layoutDirection == LayoutDirection.Rtl } ?: 0f
        drawRect(
            color = look.quoteBarColor,
            topLeft = Offset(x = left, y = 0f),
            size = Size(width = width, height = size.height),
        )
    }
    val inset = Modifier.padding(start = look.quoteBarWidth + look.quoteGap)
    ProseText(
        style = look,
        textStyle = look.quoteStyle,
        color = look.quoteColor,
        modifier = modifier.then(bar).then(inset),
        content = content,
    )
}

/**
 * A block of code in a [Prose], in the code block of the style; long lines scroll.
 *
 * @param code the code, with lines separated by `\n`.
 * @param modifier the modifier of the block.
 * @since 1.0.0
 */
@Composable
public fun ProseScope.Code(code: String, modifier: Modifier = Modifier) {
    CodeBlock(modifier = modifier, style = style.codeBlock) { CodeBlockContent(code = code) }
}

/**
 * A horizontal rule that separates two parts of a [Prose].
 *
 * @param modifier the modifier of the rule.
 * @since 1.0.0
 */
@Composable
public fun ProseScope.Rule(modifier: Modifier = Modifier) {
    Separator(modifier = modifier, style = SeparatorStyle(thickness = style.ruleThickness, color = style.ruleColor))
}

@Composable
private fun ProseList(
    style: ProseStyle,
    modifier: Modifier,
    content: ProseListScope.() -> Unit,
    marker: @Composable (index: Int) -> Unit,
) {
    val items = ProseListScopeImpl().apply(content).items
    val list = Modifier.semantics { collectionInfo = CollectionInfo(rowCount = items.size, columnCount = 1) }
    val line = firstLineOf(style.paragraphStyle)
    Column(modifier = modifier.then(list), verticalArrangement = Arrangement.spacedBy(style.listGap)) {
        items.forEachIndexed { index, item ->
            val place = CollectionItemInfo(rowIndex = index, rowSpan = 1, columnIndex = 0, columnSpan = 1)
            Row(modifier = Modifier.semantics { collectionItemInfo = place }) {
                Box(
                    modifier = Modifier
                        .widthIn(min = style.listIndent.scaledWithText())
                        .heightIn(min = line)
                        .padding(end = style.markerGap),
                    contentAlignment = Alignment.CenterEnd,
                ) { marker(index) }
                ProseText(
                    style = style,
                    textStyle = style.paragraphStyle,
                    color = style.contentColor,
                    modifier = Modifier.weight(1f),
                    content = item,
                )
            }
        }
    }
}

@Composable
private fun firstLineOf(textStyle: TextStyle): Dp {
    val leading = textStyle.lineHeight
    val height = (textStyle.fontSize * leading.value).takeIf { leading.isEm } ?: leading
    return with(LocalDensity.current) { height.toDp() }
}
