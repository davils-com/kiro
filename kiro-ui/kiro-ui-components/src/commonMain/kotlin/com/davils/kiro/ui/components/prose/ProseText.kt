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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.pressableCursor
import com.davils.kiro.ui.core.focus.focusAnchor
import kotlin.math.roundToInt

@Composable
internal fun ProseText(
    style: ProseStyle,
    textStyle: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    content: ProseTextScope.() -> Unit,
) {
    val scope = ProseTextScopeImpl(style).apply(content)
    val text = scope.build()
    var measured by remember { mutableStateOf<TextLayoutResult?>(null) }
    val current = measured?.takeIf { result -> result.layoutInput.text == text }
    Layout(
        content = {
            val colored = textStyle.copy(color = color)
            BasicText(text = text, style = colored, onTextLayout = { result -> measured = result })
            scope.links.forEachIndexed { index, link ->
                key(index) { Link(link = link, segments = current.segmentsOf(link), style = style) }
            }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val body = measurables.first().measure(constraints)
        val overlays = measurables.drop(1).map(::overlayOf)
        val lines = mapOf<AlignmentLine, Int>(FirstBaseline to body[FirstBaseline], LastBaseline to body[LastBaseline])
        layout(width = body.width, height = body.height, alignmentLines = lines) {
            body.place(x = 0, y = 0)
            overlays.forEach { (placeable, bounds) ->
                placeable.place(x = bounds.left.roundToInt(), y = bounds.top.roundToInt())
            }
        }
    }
}

@Composable
private fun Link(link: ProseLink, segments: List<Rect>, style: ProseStyle) {
    val source = remember { MutableInteractionSource() }
    val click by rememberUpdatedState(link.onClick)
    segments.forEachIndexed { index, bounds ->
        val outlined = Modifier
            .layoutId(bounds)
            .focusOutline(source = source, shape = style.linkShape)
            .pressableCursor()
        val control = outlined.then(
            Modifier
                .focusAnchor()
                .clickable(interactionSource = source, indication = null, role = Role.Button) { click() }
                .semantics { contentDescription = link.text },
        )
        val rest = outlined.pointerInput(Unit) { detectTapGestures { click() } }
        Box(modifier = control.takeIf { index == 0 } ?: rest)
    }
}

private fun overlayOf(measurable: Measurable): Pair<Placeable, Rect> {
    val bounds = measurable.layoutId as? Rect ?: Rect.Zero
    val size = Constraints.fixed(width = bounds.width.roundToInt(), height = bounds.height.roundToInt())
    return measurable.measure(size) to bounds
}

private fun TextLayoutResult?.segmentsOf(link: ProseLink): List<Rect> {
    val layout = this?.takeIf { link.end > link.start } ?: return emptyList()
    val lines = layout.getLineForOffset(link.start)..layout.getLineForOffset(link.end - 1)
    return lines.map { line -> layout.segmentOf(line = line, link = link) }
}

private fun TextLayoutResult.segmentOf(line: Int, link: ProseLink): Rect {
    val from = maxOf(a = link.start, b = getLineStart(line))
    val until = minOf(a = link.end, b = getLineEnd(lineIndex = line, visibleEnd = true))
    val first = getBoundingBox(from)
    val last = getBoundingBox(maxOf(a = until - 1, b = from))
    return Rect(
        left = minOf(a = first.left, b = last.left),
        top = getLineTop(line),
        right = maxOf(a = first.right, b = last.right),
        bottom = getLineBottom(line),
    )
}
