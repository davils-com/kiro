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

package com.davils.kiro.ui.components.dock

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.primitive.interaction.isLeaving
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.roving.RovingFocusEffect
import com.davils.kiro.ui.components.primitive.roving.rememberRovingFocus
import com.davils.kiro.ui.components.primitive.roving.rovingKeys
import com.davils.kiro.ui.components.primitive.roving.rovingStop
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import kotlin.math.roundToInt

/**
 * A shelf of icon buttons that grow under the pointer, the nearer the more, each named by a label while the pointer or
 * the keyboard is on it.
 *
 * Use it for the few tools or places a person reaches for all the time. The dock is a toolbar: it takes the focus
 * once, the arrow keys move between its items and Home and End reach the first and the last one. The growth, its
 * reach and its curve are values of the style; nothing grows while the motion of the theme is reduced. The dock keeps
 * its place in the layout; what grows reaches out of it.
 *
 * @param modifier the modifier of the dock.
 * @param style the look of the dock.
 * @param indicator the mark below an active item, by default the dot of the style.
 * @param content the items, declared in the scope with [DockScope.item].
 * @since 1.0.0
 */
@Composable
public fun Dock(
    modifier: Modifier = Modifier,
    style: DockStyle = dockStyle(),
    indicator: @Composable () -> Unit = { DockIndicator(style = style) },
    content: DockScope.() -> Unit,
) {
    val entries = DockScopeImpl().apply(content).entries
    val places = itemKeysOf(entries.map { entry -> entry?.key })
    val items = entries.filterNotNull()
    val enabled = items.map { item -> item.isEnabled }
    val roving = rememberRovingFocus(items.map { item -> item.key })
    val stop = rovingStop(preferred = roving.stop, isEnabled = enabled)
    val isMirrored = LocalLayoutDirection.current == LayoutDirection.Rtl
    val metrics = metricsOf(entries = entries, style = style)
    var pointer by remember { mutableStateOf<Float?>(null) }
    val spread = remember { mutableFloatStateOf(0f) }
    val keys = Modifier.rovingKeys(
        orientation = Orientation.Horizontal,
        isReversed = isMirrored,
        isEnabled = { enabled },
        current = { stop },
        onTarget = roving::moveTo,
    )
    RovingFocusEffect(roving = roving, stop = stop)
    val measured = rememberUpdatedState(metrics)
    val tracking = Modifier.trackingPointer(metrics = measured, isMirrored = isMirrored) { along -> pointer = along }
    val shelf = Modifier
        .semantics { isTraversalGroup = true }
        .then(keys)
        .drawBehind { drawShelf(spread = spread.floatValue, style = style) }
        .then(tracking)
        .padding(style.padding)
    Layout(
        content = {
            entries.forEachIndexed { position, entry ->
                key(places[position]) {
                    if (entry == null) DockSeparator(style = style)
                    entry?.let { item ->
                        val order = items.indexOf(item)
                        DockItem(
                            entry = item,
                            scale = metrics.magnifier.scaleAt(metrics.distanceTo(index = position, pointer = pointer)),
                            isTabbable = order == stop,
                            style = style,
                            modifier = roving.item(order),
                            indicator = indicator,
                        )
                    }
                }
            }
        },
        modifier = modifier.then(shelf),
        measurePolicy = remember(key1 = metrics.resting, key2 = metrics.cross, key3 = metrics.gap) {
            DockLayout(resting = metrics.resting, cross = metrics.cross, gap = metrics.gap, spread = spread)
        },
    )
}

private fun Modifier.trackingPointer(
    metrics: State<DockMetrics>,
    isMirrored: Boolean,
    onMove: (Float?) -> Unit,
): Modifier = pointerInput(key1 = metrics, key2 = isMirrored) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull()?.takeIf { !event.isLeaving() }
            onMove(change?.let { moved -> metrics.value.along(x = moved.position.x, isMirrored = isMirrored) })
        }
    }
}

@Composable
private fun metricsOf(entries: List<DockEntry?>, style: DockStyle): DockMetrics {
    val item = style.itemSize.scaledWithText()
    val cross = item + style.indicatorGap + style.indicatorSize
    val magnification = 1f.takeIf { theme.motion.isReduced } ?: style.magnification
    return with(LocalDensity.current) {
        val gap = style.gap.toPx()
        val sizes = entries.map { entry -> item.toPx().takeIf { entry != null } ?: style.separatorThickness.toPx() }
        val reach = style.reach.toPx()
        val magnifier = DockMagnifier(magnification = magnification, reach = reach, curve = style.curve)
        DockMetrics(
            magnifier = magnifier,
            centers = magnifier.centersOf(sizes = sizes, gap = gap),
            resting = (sizes.sum() + gap * (sizes.size - 1).coerceAtLeast(minimumValue = 0)).roundToInt(),
            cross = cross.roundToPx(),
            gap = style.gap.roundToPx(),
            padding = style.padding.toPx(),
        )
    }
}

private fun DrawScope.drawShelf(spread: Float, style: DockStyle) {
    val extra = spread.coerceAtLeast(minimumValue = 0f)
    val stroke = style.border.width.toPx()
    val area = Size(width = size.width + extra, height = size.height)
    val inner = Size(width = area.width - stroke, height = area.height - stroke)
    val outline = style.shape.createOutline(size = area, layoutDirection = layoutDirection, density = this)
    val edge = style.shape.createOutline(size = inner, layoutDirection = layoutDirection, density = this)
    translate(left = -extra / 2) {
        drawOutline(outline = outline, color = style.containerColor)
        if (stroke > 0f) {
            translate(left = stroke / 2, top = stroke / 2) {
                drawOutline(outline = edge, color = style.border.color, style = Stroke(width = stroke))
            }
        }
    }
}
