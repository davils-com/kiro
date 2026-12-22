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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.davils.kiro.ui.components.floating.FloatPlacement

/**
 * Holds the position, the size and the mode of a [FloatingPanel] and changes them.
 *
 * The position is the distance of the panel from the top start corner of its container. Every change keeps the size
 * between [minSize] and [maxSize] and the panel inside its container, once the panel is shown and the container is
 * known; a container that is smaller than the smallest size wins.
 *
 * @param initialOffset the position of the panel at the start.
 * @param initialSize the size of the panel at the start.
 * @param minSize the smallest size the panel can be resized to.
 * @param maxSize the largest size the panel can be resized to, or [DpSize.Unspecified] for the size of its container.
 * @throws IllegalArgumentException if [maxSize] is smaller than [minSize].
 * @since 1.0.0
 */
@Stable
public class FloatingPanelState(
    initialOffset: DpOffset,
    initialSize: DpSize,
    private val minSize: DpSize = DpSize.Zero,
    private val maxSize: DpSize = DpSize.Unspecified,
) {
    private val largest: Size = largestOf(maxSize)
    private var frame: Rect by mutableStateOf(
        Rect(
            offset = Offset(x = initialOffset.x.value, y = initialOffset.y.value),
            size = Size(width = initialSize.width.value, height = initialSize.height.value),
        ),
    )
    private var area: Size by mutableStateOf(Size(width = Float.POSITIVE_INFINITY, height = Float.POSITIVE_INFINITY))
    private var floor: Size by mutableStateOf(Size.Zero)
    private var origin: Rect? = null

    init {
        val isOrdered = minSize.width.value <= largest.width && minSize.height.value <= largest.height
        require(isOrdered) { "The largest size $maxSize of a floating panel is smaller than its smallest $minSize." }
        frame = bounds().fit(frame)
    }

    /**
     * The distance of the panel from the top start corner of its container while it floats.
     *
     * @since 1.0.0
     */
    public val offset: DpOffset
        get() = DpOffset(x = frame.left.dp, y = frame.top.dp)

    /**
     * The size of the panel while it floats; a minimized and a maximized panel keep it for later.
     *
     * @since 1.0.0
     */
    public val size: DpSize
        get() = DpSize(width = frame.width.dp, height = frame.height.dp)

    /**
     * Whether the panel floats, is reduced to its header or fills its container.
     *
     * @since 1.0.0
     */
    public var mode: FloatingPanelMode by mutableStateOf(FloatingPanelMode.Floating)
        private set

    /**
     * Whether the panel is shown; a closed panel keeps its position, its size and its mode.
     *
     * @since 1.0.0
     */
    public var isOpen: Boolean by mutableStateOf(true)
        private set

    internal var isDragging: Boolean by mutableStateOf(false)
        private set

    internal var header: Float by mutableFloatStateOf(0f)

    /**
     * Moves the panel to a position, as far as its container allows. A maximized panel does not move.
     *
     * @param offset the distance from the top start corner of the container.
     * @since 1.0.0
     */
    public fun moveTo(offset: DpOffset) {
        if (mode == FloatingPanelMode.Maximized) return
        val placed = bounds().place(offset = Offset(x = offset.x.value, y = offset.y.value), size = extent())
        frame = Rect(offset = placed.topLeft, size = frame.size)
    }

    /**
     * Moves the panel to a [placement] at the edge of its container or to its center.
     *
     * A maximized panel stays where it is.
     *
     * @param placement the place of the panel in its container.
     * @since 1.0.0
     */
    public fun moveTo(placement: FloatPlacement) {
        val room = bounds().filled(frame).size
        val free = Offset(x = room.width - extent().width, y = room.height - extent().height)
        val share = Offset(x = (placement.horizontal + 1) / 2f, y = (placement.vertical + 1) / 2f)
        moveTo(DpOffset(x = (free.x * share.x).dp, y = (free.y * share.y).dp))
    }

    /**
     * Moves the panel by a distance, as far as its container allows. A maximized panel does not move.
     *
     * @param x how far the panel moves towards the end of its container; a negative value moves it to the start.
     * @param y how far the panel moves down; a negative value moves it up.
     * @since 1.0.0
     */
    public fun moveBy(x: Dp, y: Dp) {
        moveTo(DpOffset(x = offset.x + x, y = offset.y + y))
    }

    /**
     * Gives the panel a size, as far as its limits and its container allow. Only a floating panel is resized.
     *
     * @param size the new size.
     * @since 1.0.0
     */
    public fun resizeTo(size: DpSize) {
        resizeBy(width = size.width - this.size.width, height = size.height - this.size.height)
    }

    /**
     * Grows the panel at its end and its bottom edge, as far as its limits and its container allow. Only a floating
     * panel is resized.
     *
     * @param width how much wider the panel gets; a negative value makes it narrower.
     * @param height how much taller the panel gets; a negative value makes it shorter.
     * @since 1.0.0
     */
    public fun resizeBy(width: Dp, height: Dp) {
        if (mode != FloatingPanelMode.Floating) return
        val delta = Offset(x = width.value, y = height.value)
        frame = bounds().resize(frame = frame, edge = ResizeEdge.BottomEnd, delta = delta)
    }

    /**
     * Reduces the panel to its header.
     *
     * @since 1.0.0
     */
    public fun minimize() {
        mode = FloatingPanelMode.Minimized
    }

    /**
     * Lets the panel fill its container.
     *
     * @since 1.0.0
     */
    public fun maximize() {
        mode = FloatingPanelMode.Maximized
    }

    /**
     * Lets a minimized or a maximized panel float again, with the size it had before.
     *
     * @since 1.0.0
     */
    public fun restore() {
        mode = FloatingPanelMode.Floating
        frame = bounds().fit(frame)
    }

    /**
     * Hides the panel.
     *
     * @since 1.0.0
     */
    public fun close() {
        isOpen = false
    }

    /**
     * Shows a closed panel again.
     *
     * @since 1.0.0
     */
    public fun open() {
        isOpen = true
    }

    override fun toString(): String = "FloatingPanelState(offset=$offset, size=$size, mode=$mode, isOpen=$isOpen)"

    internal fun contain(area: Size, floor: Size) {
        this.area = area
        this.floor = floor
        if (mode == FloatingPanelMode.Floating) frame = bounds().fit(frame)
    }

    internal fun shown(area: Size, floor: Size): Rect {
        val bounds = bounds(area = area, floor = floor)
        return when (mode) {
            FloatingPanelMode.Floating -> bounds.fit(frame)
            FloatingPanelMode.Minimized -> bounds.place(offset = frame.topLeft, size = extent())
            FloatingPanelMode.Maximized -> bounds.filled(frame)
        }
    }

    internal fun begin() {
        origin = frame
        isDragging = true
    }

    internal fun dragTo(delta: Offset) {
        val start = origin ?: frame
        moveTo(DpOffset(x = (start.left + delta.x).dp, y = (start.top + delta.y).dp))
    }

    internal fun stretchTo(edge: ResizeEdge, delta: Offset) {
        if (mode != FloatingPanelMode.Floating) return
        frame = bounds().resize(frame = origin ?: frame, edge = edge, delta = delta)
    }

    internal fun end() {
        origin = null
        isDragging = false
    }

    private fun extent(): Size {
        if (mode == FloatingPanelMode.Minimized) return Size(width = frame.width, height = header)
        return frame.size
    }

    private fun bounds(area: Size = this.area, floor: Size = this.floor): FrameBounds {
        val smallest = Size(
            width = maxOf(a = minSize.width.value, b = floor.width),
            height = maxOf(a = minSize.height.value, b = floor.height),
        )
        return FrameBounds(area = area, min = smallest, max = largest)
    }
}

/**
 * Remembers the [FloatingPanelState] of a [FloatingPanel].
 *
 * @param size the size of the panel at the start.
 * @param offset the distance of the panel from the top start corner of its container at the start.
 * @param minSize the smallest size the panel can be resized to.
 * @param maxSize the largest size the panel can be resized to, or [DpSize.Unspecified] for the size of its container.
 * @return the remembered state.
 * @throws IllegalArgumentException if [maxSize] is smaller than [minSize].
 * @since 1.0.0
 */
@Composable
public fun rememberFloatingPanelState(
    size: DpSize,
    offset: DpOffset = DpOffset.Zero,
    minSize: DpSize = DpSize.Zero,
    maxSize: DpSize = DpSize.Unspecified,
): FloatingPanelState = remember {
    FloatingPanelState(initialOffset = offset, initialSize = size, minSize = minSize, maxSize = maxSize)
}

private fun largestOf(maxSize: DpSize): Size {
    if (maxSize.isSpecified) return Size(width = maxSize.width.value, height = maxSize.height.value)
    return Size(width = Float.POSITIVE_INFINITY, height = Float.POSITIVE_INFINITY)
}
