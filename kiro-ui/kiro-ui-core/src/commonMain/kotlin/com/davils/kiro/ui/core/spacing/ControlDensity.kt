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

package com.davils.kiro.ui.core.spacing

import androidx.compose.runtime.Immutable

/**
 * How tightly the controls of a theme are packed. The sizes of the controls grow and shrink with its [scale], so one
 * value turns an airy form into a dense table of data.
 *
 * @property scale the size of a control as a multiple of its regular size.
 * @since 1.0.0
 */
@Immutable
public class ControlDensity(
    public val scale: Float,
) {
    init {
        val isPositive = scale.isFinite() && scale > 0f
        require(isPositive) { "The scale of the density must be a positive number" }
    }

    /**
     * Returns a copy of this [ControlDensity] with the given values replaced and every other value kept.
     *
     * @param scale the new value of [scale].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(scale: Float = this.scale): ControlDensity = ControlDensity(
        scale = scale,
    )

    override fun equals(other: Any?): Boolean = other is ControlDensity && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ControlDensity(" +
        "scale=$scale)"

    private fun values(): List<Any?> = listOf(
        scale,
    )

    /**
     * The densities that ship with Kiro.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The density of tables, toolbars and other screens that show a lot at once.
         *
         * @since 1.0.0
         */
        public val Compact: ControlDensity = ControlDensity(scale = 0.85f)

        /**
         * The density of Kiro unless a theme asks for another one.
         *
         * @since 1.0.0
         */
        public val Regular: ControlDensity = ControlDensity(scale = 1f)

        /**
         * The density of forms and of screens that are used by touch.
         *
         * @since 1.0.0
         */
        public val Comfortable: ControlDensity = ControlDensity(scale = 1.2f)
    }
}
