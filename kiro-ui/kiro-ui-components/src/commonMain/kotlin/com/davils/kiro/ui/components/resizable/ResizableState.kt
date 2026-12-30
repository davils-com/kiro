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

package com.davils.kiro.ui.components.resizable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.math.abs
import kotlin.math.withSign

private const val TOTAL: Float = 100f
private const val TOLERANCE: Float = 0.01f

/**
 * Holds the sizes of the panels of a [ResizablePanelGroup] and changes them.
 *
 * Sizes are in percent of the space that the handles leave and always add up to 100. A move of a handle grows the
 * panels on one side and shrinks those on the other side, each within its limits, nearest panels first.
 *
 * @param initialSizes the sizes of the panels at the start, which must not be empty and must add up to 100.
 * @throws IllegalArgumentException if [initialSizes] is empty or does not add up to 100.
 * @since 1.0.0
 */
@Stable
public class ResizableState(initialSizes: List<Float>) {
    init {
        require(initialSizes.isNotEmpty()) { "A resizable group needs at least one panel size." }
        val total = initialSizes.sum()
        require(abs(total - TOTAL) < TOLERANCE) { "The panel sizes must add up to 100 percent, not $total." }
    }

    /**
     * The current sizes of the panels, in percent and in the order of the panels.
     *
     * @since 1.0.0
     */
    public var sizes: List<Float> by mutableStateOf(initialSizes.toList())
        private set

    internal var isDragging: Boolean by mutableStateOf(false)
        private set

    internal var panels: List<ResizablePanel> = emptyList()
    internal var contentSizes: List<Float> = emptyList()

    private var origin: List<Float>? = null
    private var restored: Map<Int, Float> = emptyMap()

    /**
     * Moves a handle, as far as the limits of the panels allow.
     *
     * @param handle the index of the handle, `0` for the handle after the first panel.
     * @param delta how far to move the handle, in percent; a positive value grows the panels before the handle.
     * @throws IllegalArgumentException if the group has no handle with the index [handle].
     * @since 1.0.0
     */
    public fun resize(handle: Int, delta: Float) {
        require(handle in 0 until sizes.lastIndex) { "The group has no handle $handle." }
        sizes = moved(from = sizes, handle = handle, delta = delta)
    }

    /**
     * Collapses a panel to its collapsed size and remembers its size for [expand].
     *
     * Nothing happens if the panel is not collapsible or the group is not shown yet.
     *
     * @param panel the index of the panel.
     * @since 1.0.0
     */
    public fun collapse(panel: Int) {
        val target = panels.getOrNull(panel)?.takeIf { it.isCollapsible } ?: return
        if (isCollapsed(panel)) return
        restored = restored + (panel to sizes[panel])
        moveTo(panel = panel, size = target.collapsedSize, limits = limitsOf(collapsing = panel))
    }

    /**
     * Expands a panel to the size it had before [collapse], or to its minimum size if there is none.
     *
     * Nothing happens if the group has no such panel or is not shown yet.
     *
     * @param panel the index of the panel.
     * @since 1.0.0
     */
    public fun expand(panel: Int) {
        val target = panels.getOrNull(panel) ?: return
        val least = limitOf(index = panel, collapsing = null)
        val size = maxOf(a = restored[panel] ?: target.limits.start, b = least.start)
        restored = restored - panel
        moveTo(panel = panel, size = size, limits = limitsOf(collapsing = panel))
    }

    /**
     * Returns whether a panel is collapsed.
     *
     * @param panel the index of the panel.
     * @return `true` if the panel is collapsible and has its collapsed size, `false` otherwise.
     * @since 1.0.0
     */
    public fun isCollapsed(panel: Int): Boolean {
        val size = sizes.getOrNull(panel) ?: return false
        return isCollapsed(panel = panel, size = size)
    }

    private fun isCollapsed(panel: Int, size: Float): Boolean {
        val target = panels.getOrNull(panel)?.takeIf { it.isCollapsible } ?: return false
        return abs(size - target.collapsedSize) < TOLERANCE
    }

    internal fun follow(sizes: List<Float>) {
        val isFitting = !isDragging && sizes.size == this.sizes.size
        if (isFitting) this.sizes = sizes
    }

    internal fun begin() {
        origin = sizes
        isDragging = true
    }

    internal fun dragTo(handle: Int, delta: Float) {
        val start = origin ?: sizes
        sizes = moved(from = start, handle = handle, delta = delta)
    }

    internal fun reachOf(handle: Int, delta: Float): Float {
        val start = origin ?: sizes
        val reached = moved(from = start, handle = handle, delta = delta)
        return reached.take(handle + 1).sum() - start.take(handle + 1).sum()
    }

    internal fun end() {
        origin = null
        isDragging = false
    }

    private fun moved(from: List<Float>, handle: Int, delta: Float): List<Float> {
        val limits = limitsOf()
        val growing = handle.takeIf { delta > 0f } ?: (handle + 1)
        val isOpening = delta != 0f && isCollapsed(panel = growing, size = from[growing])
        val missing = (limits[growing].start - from[growing]).takeIf { isOpening } ?: 0f
        val distance = maxOf(a = abs(delta), b = missing)
        return resized(sizes = from, handle = handle, delta = distance.withSign(delta), limits = limits)
    }

    private fun moveTo(panel: Int, size: Float, limits: List<ClosedFloatingPointRange<Float>>) {
        val isLast = panel == sizes.lastIndex
        val handle = (panel - 1).takeIf { isLast } ?: panel
        val change = size - sizes[panel]
        val delta = (-change).takeIf { isLast } ?: change
        sizes = resized(sizes = sizes, handle = handle, delta = delta, limits = limits)
    }

    private fun limitsOf(collapsing: Int? = null): List<ClosedFloatingPointRange<Float>> =
        sizes.indices.map { index -> limitOf(index = index, collapsing = collapsing) }

    private fun limitOf(index: Int, collapsing: Int?): ClosedFloatingPointRange<Float> {
        val panel = panels.getOrNull(index)
        val limits = keptOf(limits = panel?.limits ?: 0f..TOTAL, index = index)
        val floor = floorOf(panel = panel, isCollapsing = index == collapsing) ?: return limits
        return minOf(a = floor, b = limits.start)..limits.endInclusive
    }

    private fun keptOf(limits: ClosedFloatingPointRange<Float>, index: Int): ClosedFloatingPointRange<Float> {
        val content = contentSizes.getOrNull(index) ?: 0f
        return maxOf(a = limits.start, b = minOf(a = content, b = limits.endInclusive))..limits.endInclusive
    }

    private fun floorOf(panel: ResizablePanel?, isCollapsing: Boolean): Float? {
        if (panel == null || !isCollapsing) return null
        return panel.collapsedSize
    }
}

/**
 * Creates a [ResizableState] and remembers it across recompositions.
 *
 * @param sizes the sizes of the panels at the start, in percent, which must add up to 100.
 * @return the remembered state.
 * @throws IllegalArgumentException if [sizes] is empty or does not add up to 100.
 * @since 1.0.0
 */
@Composable
public fun rememberResizableState(vararg sizes: Float): ResizableState = remember { ResizableState(sizes.toList()) }
