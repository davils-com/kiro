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

package com.davils.kiro.ui.components.dial

import androidx.compose.runtime.Immutable

private const val DEFAULT_MAX: Float = 100f

/**
 * The values a [CircularSlider] takes: a range and the step between two neighbors.
 *
 * A value is brought into [range] and onto the nearest step, counted from the start of the range.
 *
 * @property range the lowest and the highest value.
 * @property step how far an arrow key changes the value, and the grid a dragged value is brought onto.
 * @throws IllegalArgumentException if [step] is not positive and finite or [range] is empty.
 * @since 1.0.0
 */
@Immutable
public class CircularSliderScale(
    public val range: ClosedFloatingPointRange<Float> = 0f..DEFAULT_MAX,
    public val step: Float = 1f,
) {
    internal val dial: DialScale = DialScale(range = range, step = step)

    /**
     * Returns a copy of this [CircularSliderScale] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        range: ClosedFloatingPointRange<Float> = this.range,
        step: Float = this.step,
    ): CircularSliderScale = CircularSliderScale(range = range, step = step)

    override fun equals(other: Any?): Boolean = other is CircularSliderScale && dial == other.dial

    override fun hashCode(): Int = dial.hashCode()

    override fun toString(): String = "CircularSliderScale(range=$range, step=$step)"
}
