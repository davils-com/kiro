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

package com.davils.kiro.ui.components.primitive.linkedtext

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.layout.boundedNaturalSize
import com.davils.kiro.ui.core.layout.fittingConstraints
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.math.roundToInt

/**
 * Shows a text whose links are controls of their own, which the Tab key reaches and Enter and Space activate.
 *
 * @param text the text with its styles.
 * @param links the links, in the order of the text.
 * @param style the text style, with its color.
 * @param linkShape the shape of the focus outline of a link.
 * @param modifier the modifier of the text.
 * @param inlineContent what stands in the place of the marked parts of [text].
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun LinkedText(
    text: AnnotatedString,
    links: List<TextLink>,
    style: TextStyle,
    linkShape: Shape,
    modifier: Modifier = Modifier,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
) {
    val measured = remember { mutableStateOf<TextLayoutResult?>(null) }
    Layout(
        content = {
            BasicText(
                text = text,
                modifier = Modifier.boundedNaturalSize(),
                style = style,
                onTextLayout = { result -> measured.value = result },
                inlineContent = inlineContent,
            )
            if (links.isNotEmpty()) Links(text = text, links = links, measured = measured, shape = linkShape)
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val body = measurables.first().measure(constraints)
        val overlays = measurables.drop(1).map(::overlayOf)
        val lines = mapOf<AlignmentLine, Int>(FirstBaseline to body[FirstBaseline], LastBaseline to body[LastBaseline])
        layout(width = body.width, height = body.height, alignmentLines = lines) {
            body.place(x = 0, y = 0)
            overlays.forEach { [placeable, bounds] ->
                placeable.place(x = bounds.left.roundToInt(), y = bounds.top.roundToInt())
            }
        }
    }
}

@Composable
private fun Links(text: AnnotatedString, links: List<TextLink>, measured: State<TextLayoutResult?>, shape: Shape) {
    val current = measured.value?.takeIf { result -> result.layoutInput.text == text }
    links.forEachIndexed { index, link ->
        key(index) { Link(link = link, segments = current.segmentsOf(link), shape = shape) }
    }
}

@Composable
private fun Link(link: TextLink, segments: List<Rect>, shape: Shape) {
    val source = remember { MutableInteractionSource() }
    val click by rememberUpdatedState(link.onClick)
    segments.forEachIndexed { index, bounds ->
        val outlined = Modifier
            .layoutId(bounds)
            .focusOutline(source = source, shape = shape)
            .pressableCursor()
        val control = outlined.then(
            Modifier
                .focusAnchor()
                .clickable(interactionSource = source, indication = null, role = Role.Button) { click() }
                .semantics { contentDescription = link.label },
        )
        val rest = outlined.pointerInput(Unit) { detectTapGestures { click() } }
        Box(modifier = control.takeIf { index == 0 } ?: rest)
    }
}

private fun overlayOf(measurable: Measurable): Pair<Placeable, Rect> {
    val bounds = measurable.layoutId as? Rect ?: Rect.Zero
    val width = bounds.width.roundToInt()
    val height = bounds.height.roundToInt()
    val size = fittingConstraints(minWidth = width, maxWidth = width, minHeight = height, maxHeight = height)
    return measurable.measure(size) to bounds
}

private fun TextLayoutResult?.segmentsOf(link: TextLink): List<Rect> {
    val layout = this?.takeIf { link.end > link.start } ?: return emptyList()
    val lines = layout.getLineForOffset(link.start)..layout.getLineForOffset(link.end - 1)
    return lines.map { line -> layout.segmentOf(line = line, link = link) }
}

private fun TextLayoutResult.segmentOf(line: Int, link: TextLink): Rect {
    val from = maxOf(a = link.start, b = getLineStart(line))
    val until = minOf(a = link.end, b = getLineEnd(lineIndex = line, visibleEnd = true))
    val ends = listOf(from, maxOf(a = until - 1, b = from)).map { offset -> getBoundingBox(offset) }
    return Rect(
        left = ends.minOf(Rect::left),
        top = getLineTop(line),
        right = ends.maxOf(Rect::right),
        bottom = getLineBottom(line),
    )
}
