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

package com.davils.kiro.ui.components.floating

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

private const val HALF: Float = 0.5f

/**
 * Pins a small element, such as a badge, a dot or a counter, to a corner or an edge of its content.
 *
 * The content keeps its own size and its place in the layout; the pinned element takes no space and lies half outside
 * of the content by default. Start and end follow the direction of the text. The pinned element says nothing by
 * itself: give it a text or a content description when it carries a meaning, such as the number of unread messages.
 *
 * @param floating the element that is pinned.
 * @param modifier the modifier of the content with its pinned element.
 * @param placement the corner or the edge the element is pinned to.
 * @param style how far the element lies outside of the content and its offsets.
 * @param content the content the element is pinned to.
 * @since 1.0.0
 */
@Composable
public fun Floating(
    floating: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    placement: FloatPlacement = FloatPlacement.TopEnd,
    style: FloatingStyle = floatingStyle(),
    content: @Composable () -> Unit,
) {
    Layout(
        content = {
            Box { content() }
            Box { floating() }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val body = measurables.first().measure(constraints)
        val pinned = measurables.last().measure(Constraints())
        val inward = IntOffset(x = style.offsetX.roundToPx(), y = style.offsetY.roundToPx())
        val position = FloatPosition(outside = style.outside, offset = inward).of(
            placement = placement,
            content = IntSize(width = body.width, height = body.height),
            floating = IntSize(width = pinned.width, height = pinned.height),
        )
        layout(width = body.width, height = body.height) {
            body.placeRelative(x = 0, y = 0)
            pinned.placeRelative(position = position)
        }
    }
}

internal fun defaultFloatingStyle(theme: Theme): FloatingStyle =
    FloatingStyle(outside = HALF, offsetX = theme.spacing(0f), offsetY = theme.spacing(0f))
