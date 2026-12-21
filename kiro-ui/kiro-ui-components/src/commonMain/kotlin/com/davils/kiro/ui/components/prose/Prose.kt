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

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.primitive.linkColor
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.TextSize

private const val MAX_WIDTH_STEPS: Float = 168f
private const val BLOCK_STEPS: Float = 4f
private const val INDENT_STEPS: Float = 6f
private const val BULLET_STEPS: Float = 1.5f

/**
 * Sets long text, such as an article or a page of documentation: headings of four levels, paragraphs, bulleted and
 * numbered lists, block quotes, code and horizontal rules, with the text styles and the distances of one style.
 *
 * The blocks stand below each other, a heading with more space above it, and no line grows longer than the style
 * allows, so that the text stays easy to read on a wide page. Declare the blocks in the scope: [Heading], [Paragraph],
 * [BulletList], [NumberedList], [Quote], [Code] and [Rule]. Any other composable is a block as well, such as an image.
 *
 * @param modifier the modifier of the prose.
 * @param style the typography of the prose.
 * @param content the blocks, from the top to the bottom.
 * @since 1.0.0
 */
@Composable
public fun Prose(
    modifier: Modifier = Modifier,
    style: ProseStyle = proseStyle(),
    content: @Composable ProseScope.() -> Unit,
) {
    val scope = remember(style) { ProseScopeImpl(style) }
    val width = Modifier.widthIn(max = style.maxWidth.scaledWithText())
    CompositionLocalProvider(
        LocalContentColor provides style.contentColor,
        LocalTextStyle provides style.paragraphStyle,
    ) {
        Layout(content = { scope.content() }, modifier = modifier.then(width)) { measurables, constraints ->
            val loose = Constraints(maxWidth = constraints.maxWidth)
            val placeables = measurables.map { measurable -> measurable.measure(loose) }
            val extra = style.headingGap.roundToPx()
            val gaps = gapsOf(measurables = measurables, gap = style.blockGap.roundToPx(), extra = extra)
            val tops = placeables.indices.runningFold(initial = 0) { top, index ->
                top + placeables[index].height + gaps.getOrElse(index + 1) { 0 }
            }
            val widest = placeables.maxOfOrNull { placeable -> placeable.width } ?: 0
            layout(width = constraints.constrainWidth(widest), height = constraints.constrainHeight(tops.last())) {
                placeables.forEachIndexed { index, placeable -> placeable.placeRelative(x = 0, y = tops[index]) }
            }
        }
    }
}

private fun gapsOf(measurables: List<Measurable>, gap: Int, extra: Int): List<Int> =
    measurables.mapIndexed { index, measurable ->
        val heading = extra.takeIf { measurable.layoutId == HeadingMark } ?: 0
        (gap + heading).takeIf { index > 0 } ?: 0
    }

internal fun defaultProseStyle(theme: Theme): ProseStyle {
    val scale = theme.typography.scale
    val colors = theme.colors
    val body = theme.textStyleOf(size = scale.base, lineHeight = theme.typography.leading.relaxed)
    val blocks = theme.components.resolve(CodeBlockStyleKey, theme)
    return ProseStyle(
        maxWidth = theme.spacing(MAX_WIDTH_STEPS),
        blockGap = theme.spacing(BLOCK_STEPS),
        headingGap = theme.spacing(BLOCK_STEPS),
        contentColor = colors.content.default,
        headingColor = colors.content.strong,
        heading1Style = headingStyleOf(theme = theme, size = scale.xl3),
        heading2Style = headingStyleOf(theme = theme, size = scale.xl2),
        heading3Style = headingStyleOf(theme = theme, size = scale.xl),
        heading4Style = headingStyleOf(theme = theme, size = scale.lg),
        paragraphStyle = body,
        strongWeight = FontWeight.SemiBold,
        linkColor = theme.linkColor(),
        linkShape = theme.radii.shape(theme.radii.sm),
        codeFamily = theme.typography.families.mono,
        codeColor = colors.content.strong,
        codeBackground = colors.fill.soft,
        listIndent = theme.spacing(INDENT_STEPS),
        listGap = theme.spacing(2f),
        bulletSize = theme.spacing(BULLET_STEPS),
        bulletShape = CircleShape,
        markerColor = colors.content.subtle,
        markerGap = theme.spacing(2f),
        number = ProseNumber(theme.formats)::of,
        quoteBarWidth = theme.borders.thick,
        quoteBarColor = colors.stroke.strong,
        quoteGap = theme.spacing(BLOCK_STEPS),
        quoteStyle = body.copy(fontStyle = FontStyle.Italic),
        quoteColor = colors.content.default,
        codeBlock = blocks.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Default),
        ruleThickness = theme.borders.thin,
        ruleColor = colors.stroke.default,
    )
}

private fun headingStyleOf(theme: Theme, size: TextSize): TextStyle = theme.textStyleOf(
    size = size,
    weight = FontWeight.SemiBold,
    lineHeight = theme.typography.leading.tight,
    family = theme.typography.families.heading,
)
