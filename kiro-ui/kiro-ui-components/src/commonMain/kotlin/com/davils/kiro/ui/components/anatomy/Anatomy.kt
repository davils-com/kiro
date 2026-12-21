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

package com.davils.kiro.ui.components.anatomy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke

private const val GAP_STEPS: Float = 12f
private const val LABEL_WIDTH_STEPS: Float = 48f
private const val MARKER_STEPS: Float = 5f
private const val ANCHOR_STEPS: Float = 1.5f

private val elbowsByVariant: Map<AnatomyVariant, Boolean> = mapOf(
    AnatomyVariant.Elbow to true,
    AnatomyVariant.Straight to false,
)

/**
 * A diagram for documentation that names the parts of an element: the content stands at the start, a numbered label
 * for each part in a column at the end, and a line leads from every part to its label.
 *
 * Mark a part of the content with `Modifier.anatomyPart(key)` and name it with an [AnatomyPart] of the same key; the
 * labels are numbered in the order of [parts]. The labels are real text that a screen reader reads and a person can
 * select; the lines and the dots on the parts are decoration and say nothing. A part without a mark gets its label
 * without a line.
 *
 * @param parts the parts and their labels, in the order of their numbers.
 * @param modifier the modifier of the diagram.
 * @param variant the variant, which selects how the lines run.
 * @param style the look of the diagram.
 * @param content the element that is explained, with its parts marked.
 * @since 1.0.0
 */
@Composable
public fun Anatomy(
    parts: List<AnatomyPart>,
    modifier: Modifier = Modifier,
    variant: AnatomyVariant = AnatomyVariant.Elbow,
    style: AnatomyStyle = anatomyStyle(variant),
    content: @Composable () -> Unit,
) {
    val registry = remember { AnatomyRegistry() }
    val callouts = Modifier
        .onGloballyPositioned(registry::root)
        .drawWithContent {
            drawContent()
            drawCallouts(parts = parts, registry = registry, style = style)
        }
    Layout(
        content = {
            Box(modifier = Modifier.onGloballyPositioned(registry::area)) {
                CompositionLocalProvider(LocalAnatomy provides registry, content = content)
            }
            Box(modifier = Modifier.onGloballyPositioned(registry::area)) {
                Labels(parts = parts, registry = registry, style = style)
            }
        },
        modifier = modifier.then(callouts),
    ) { measurables, constraints ->
        val gap = style.gap.roundToPx()
        val labels = measurables.last().measure(Constraints(maxWidth = constraints.maxWidth))
        val rest = (constraints.maxWidth - labels.width - gap).coerceAtLeast(0)
        val room = rest.takeIf { constraints.hasBoundedWidth } ?: Constraints.Infinity
        val body = measurables.first().measure(Constraints(maxWidth = room))
        val width = constraints.constrainWidth(body.width + gap + labels.width)
        val height = constraints.constrainHeight(maxOf(a = body.height, b = labels.height))
        layout(width = width, height = height) {
            body.placeRelative(x = 0, y = (height - body.height) / 2)
            labels.placeRelative(x = width - labels.width, y = (height - labels.height) / 2)
        }
    }
}

@Composable
private fun Labels(parts: List<AnatomyPart>, registry: AnatomyRegistry, style: AnatomyStyle) {
    SelectionContainer {
        Column(
            modifier = Modifier.widthIn(max = style.labelWidth.scaledWithText()),
            verticalArrangement = Arrangement.spacedBy(style.labelGap),
        ) {
            parts.forEachIndexed { index, part ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(style.markerGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Marker(index = index, registry = registry, style = style)
                    Text(text = part.label, style = style.labelStyle, color = style.labelColor)
                }
            }
        }
    }
}

@Composable
private fun Marker(index: Int, registry: AnatomyRegistry, style: AnatomyStyle) {
    val size = style.markerSize.scaledWithText()
    Box(
        modifier = Modifier
            .onGloballyPositioned { coordinates -> registry.marker(index = index, coordinates = coordinates) }
            .sizeIn(minWidth = size, minHeight = size)
            .surface(shape = style.markerShape, color = style.markerColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = style.number(index + 1), style = style.markerStyle, color = style.markerContentColor)
    }
}

private fun DrawScope.drawCallouts(parts: List<AnatomyPart>, registry: AnatomyRegistry, style: AnatomyStyle) {
    if (registry.version < 0) return
    val lane = registry.lane() ?: return
    val route = CalloutRoute(isElbowed = style.isElbowed)
    parts.forEachIndexed { index, part ->
        val anchor = registry.anchorOf(key = part.key, direction = layoutDirection)
        val marker = registry.markerOf(index)
        if (anchor != null && marker != null) {
            val points = route.points(
                from = anchor,
                to = edgeOf(marker = marker, from = anchor),
                bend = route.bendOf(index = index, count = parts.size, lane = lane),
            )
            drawCallout(points = points, style = style)
        }
    }
}

private fun DrawScope.drawCallout(points: List<Offset>, style: AnatomyStyle) {
    val first = points.first()
    val path = Path()
    path.moveTo(x = first.x, y = first.y)
    points.drop(1).forEach { point -> path.lineTo(x = point.x, y = point.y) }
    drawPath(path = path, color = style.lineColor, style = Stroke(width = style.lineWidth.toPx()))
    drawCircle(color = style.anchorColor, radius = style.anchorSize.toPx() / 2, center = first)
}

private fun edgeOf(marker: Rect, from: Offset): Offset {
    val x = marker.left.takeIf { from.x <= marker.center.x } ?: marker.right
    return Offset(x = x, y = marker.center.y)
}

internal fun defaultAnatomyStyle(theme: Theme, variant: AnatomyVariant): AnatomyStyle {
    val isElbowed = requireNotNull(elbowsByVariant[variant]) { "No default style for the anatomy variant $variant." }
    val colors = theme.colors
    val scale = theme.typography.scale
    return AnatomyStyle(
        gap = theme.spacing(GAP_STEPS),
        labelGap = theme.spacing(2f),
        labelWidth = theme.spacing(LABEL_WIDTH_STEPS),
        labelStyle = theme.textStyleOf(size = scale.sm),
        labelColor = colors.content.default,
        markerSize = theme.spacing(MARKER_STEPS),
        markerShape = CircleShape,
        markerColor = colors.accent.solid,
        markerContentColor = colors.accent.onSolid,
        markerStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        markerGap = theme.spacing(2f),
        number = AnatomyNumber(theme.formats)::of,
        anchorSize = theme.spacing(ANCHOR_STEPS),
        anchorColor = colors.accent.solid,
        lineColor = colors.stroke.strong,
        lineWidth = theme.borders.thin,
        isElbowed = isElbowed,
    )
}
