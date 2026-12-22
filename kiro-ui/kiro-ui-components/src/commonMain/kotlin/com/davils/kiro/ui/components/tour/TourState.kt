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

package com.davils.kiro.ui.components.tour

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.geometry.Rect

/**
 * Holds the steps of a [Tour], whether it runs and which step it shows.
 *
 * The same state goes to the [Tour] and to the [tourTarget] of every element a step points at.
 *
 * @param steps the steps of the tour, in the order they are shown.
 * @since 1.0.0
 */
@Stable
public class TourState(steps: List<TourStep>) {
    /**
     * The steps of the tour, in the order they are shown.
     *
     * @since 1.0.0
     */
    public val steps: List<TourStep> = steps.toList()

    /**
     * The index of the step that is shown, or was shown last.
     *
     * @since 1.0.0
     */
    public var index: Int by mutableIntStateOf(0)
        private set

    /**
     * Whether the tour runs.
     *
     * @since 1.0.0
     */
    public var isOpen: Boolean by mutableStateOf(false)
        private set

    /**
     * The step that is shown, or `null` while the tour does not run.
     *
     * @since 1.0.0
     */
    public val current: TourStep?
        get() = steps.getOrNull(index)?.takeIf { isOpen }

    internal val targets: SnapshotStateMap<String, Rect> = mutableStateMapOf()

    internal val owners: TourOwners = TourOwners(targets)

    internal var area: Rect by mutableStateOf(Rect.Zero)

    /**
     * Starts the tour at a step, or moves a running tour to it.
     *
     * @param index the index of the step to show.
     * @throws IllegalArgumentException if the tour has no step with the index [index].
     * @since 1.0.0
     */
    public fun start(index: Int = 0) {
        require(index in steps.indices) { "The tour has no step $index." }
        this.index = index
        isOpen = true
    }

    /**
     * Shows the next step, and ends the tour after the last one.
     *
     * @since 1.0.0
     */
    public fun next() {
        if (index >= steps.lastIndex) {
            close()
            return
        }
        index += 1
    }

    /**
     * Shows the step before, and stays on the first one.
     *
     * @since 1.0.0
     */
    public fun back() {
        index = maxOf(a = index - 1, b = 0)
    }

    /**
     * Ends the tour.
     *
     * @since 1.0.0
     */
    public fun close() {
        isOpen = false
    }

    override fun toString(): String = "TourState(index=$index, steps=${steps.size}, isOpen=$isOpen)"

    internal fun cutout(key: String): Rect? {
        val visible = targets[key]?.intersect(area)
        return visible?.takeUnless(Rect::isEmpty)?.translate(-area.topLeft)
    }
}

/**
 * Remembers the [TourState] of a [Tour].
 *
 * @param steps the steps of the tour, in the order they are shown.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberTourState(vararg steps: TourStep): TourState = remember { TourState(steps.toList()) }
