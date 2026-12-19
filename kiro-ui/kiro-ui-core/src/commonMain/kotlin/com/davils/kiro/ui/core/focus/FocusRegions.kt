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

package com.davils.kiro.ui.core.focus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.focus.internal.FocusRegionElement
import com.davils.kiro.ui.core.focus.internal.FocusRegionNode

/**
 * The [FocusRegions] of the window, or null where none are provided.
 *
 * @since 1.0.0
 */
public val LocalFocusRegions: ProvidableCompositionLocal<FocusRegions?> = staticCompositionLocalOf { null }

/**
 * The regions of a window, such as its sidebar, its toolbar and its content, between which the focus moves as a whole,
 * usually with F6 and Shift+F6. Each region returns the focus to the element that held it last.
 *
 * The order follows the layout: from the top to the bottom, and from the start to the end where regions begin at the
 * same height. Use it on the thread of the user interface.
 *
 * @since 1.0.0
 */
@Stable
public class FocusRegions {
    private val regions: MutableList<FocusRegionNode> = mutableListOf()

    /**
     * Moves the focus to the next region, and from the last one to the first.
     *
     * @return whether a region took the focus.
     * @since 1.0.0
     */
    public fun next(): Boolean = move(step = 1)

    /**
     * Moves the focus to the previous region, and from the first one to the last.
     *
     * @return whether a region took the focus.
     * @since 1.0.0
     */
    public fun previous(): Boolean = move(step = -1)

    override fun toString(): String = "FocusRegions(regions=${regions.size})"

    internal fun add(region: FocusRegionNode) {
        regions += region
    }

    internal fun remove(region: FocusRegionNode) {
        regions -= region
    }

    private fun move(step: Int): Boolean {
        val ordered = regions.filter { region -> region.isPlaced }.sortedWith(FocusRegionNode.ORDER)
        if (ordered.isEmpty()) return false
        val current = ordered.indexOfLast { region -> region.state.hasFocus }
        val start = current.takeIf { found -> found >= 0 || step > 0 } ?: 0
        val steps = ordered.indices.map { offset -> start + step * (offset + 1) }
        return steps.any { target -> ordered[target.mod(ordered.size)].state.requestFocus() }
    }
}

/**
 * Makes this element a region of [LocalFocusRegions] and a [focusScope] of its own.
 *
 * @param state the state of the scope of the region.
 * @param regions the regions it belongs to; nothing but a scope when null.
 * @return the modifier.
 * @since 1.0.0
 */
@Composable
public fun Modifier.focusRegion(
    state: FocusScopeState = rememberFocusScopeState(),
    regions: FocusRegions? = LocalFocusRegions.current,
): Modifier {
    val scoped = focusScope(state)
    return regions?.let { found -> scoped.then(FocusRegionElement(regions = found, state = state)) } ?: scoped
}
