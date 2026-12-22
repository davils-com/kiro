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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.focus.LocalInputModality
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.core.style.Border
import kotlinx.coroutines.flow.collectLatest

/**
 * A highlight that moves and resizes between items: to the item under the pointer, else to the item that holds the
 * focus, else to the selected item, such as the links of a navigation or the rows of a list.
 *
 * The items mark themselves with [MotionHighlightScope.highlightItem] anywhere inside the content; the highlight is
 * drawn behind them in flat color and travels on a spring that snaps while the theme asks for reduced motion. While the
 * keyboard is on an item, a ring around the highlight shows the focus. It is a picture only: the items keep their own
 * names, roles and selection for a screen reader.
 *
 * @param modifier the modifier of the area that holds the items.
 * @param selectedIndex the index of the selected item, where the highlight rests, or `null` for none.
 * @param style the look and the motion of the highlight.
 * @param content the items, laid out as the caller likes, each marked with its index.
 * @since 1.0.0
 */
@Composable
public fun MotionHighlight(
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    style: MotionHighlightStyle = motionHighlightStyle(),
    content: @Composable MotionHighlightScope.() -> Unit,
) {
    val tracker = remember { HighlightTracker() }
    SideEffect { tracker.selected = selectedIndex }
    val motion = remember { HighlightMotion() }
    LaunchedEffect(key1 = tracker, key2 = style.movement) {
        snapshotFlow { tracker.target }.collectLatest { target ->
            motion.follow(target = target, movement = style.movement)
        }
    }
    val scope = remember(tracker) { MotionHighlightScopeImpl(tracker) }
    val modality = LocalInputModality.current
    val area = Modifier
        .onGloballyPositioned { coordinates -> tracker.origin = coordinates.positionInRoot() }
        .drawWithCache {
            val ring = Stroke(width = style.ringWidth.toPx())
            onDrawBehind {
                val isRinged = tracker.isFocusCurrent && modality?.isKeyboard != false
                if (motion.isShown) drawHighlight(rect = motion.value, style = style, ring = ring.takeIf { isRinged })
            }
        }
    Box(modifier = modifier.then(area)) { scope.content() }
}

private fun DrawScope.drawHighlight(rect: Rect, style: MotionHighlightStyle, ring: Stroke?) {
    val radius = style.radius.toPx()
    val corner = CornerRadius(x = radius, y = radius)
    drawRoundRect(color = style.color, topLeft = rect.topLeft, size = rect.size, cornerRadius = corner)
    val border = Stroke(width = style.border.width.toPx())
    if (border.width > 0f) drawOutline(rect = rect, radius = radius, color = style.border.color, stroke = border)
    if (ring != null) drawOutline(rect = rect, radius = radius, color = style.ringColor, stroke = ring)
}

private fun DrawScope.drawOutline(rect: Rect, radius: Float, color: Color, stroke: Stroke) {
    val inset = stroke.width / 2f
    drawRoundRect(
        color = color,
        topLeft = rect.topLeft + Offset(x = inset, y = inset),
        size = Size(width = rect.width - stroke.width, height = rect.height - stroke.width),
        cornerRadius = CornerRadius(x = radius - inset, y = radius - inset),
        style = stroke,
    )
}

internal fun defaultMotionHighlightStyle(theme: Theme): MotionHighlightStyle = MotionHighlightStyle(
    color = theme.colors.fill.hover,
    radius = theme.radii.md,
    border = Border(
        width = theme.borders.thin.takeIf { theme.contrast == Contrast.High } ?: 0.dp,
        color = theme.colors.stroke.strong,
    ),
    ringColor = theme.colors.stroke.focus,
    ringWidth = theme.borders.thick,
    movement = theme.motion.springOf(theme.motion.indicator.leading),
)
