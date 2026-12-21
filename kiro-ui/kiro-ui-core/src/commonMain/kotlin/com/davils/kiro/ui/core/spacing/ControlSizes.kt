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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * The sizes of the controls of a theme. A button, an input and a select of the same size share these measures, so they
 * line up in a row.
 *
 * @property xs the measures of an extra small control.
 * @property sm the measures of a small control.
 * @property md the measures of a control of the default size.
 * @property lg the measures of a large control.
 * @property density the density the measures were made for, by which a layout scales its own distances.
 * @since 1.0.0
 */
@Immutable
public class ControlSizes(
    public val xs: ControlSize,
    public val sm: ControlSize,
    public val md: ControlSize,
    public val lg: ControlSize,
    public val density: ControlDensity,
) {
    /**
     * Returns a copy of this [ControlSizes] with the given values replaced and every other value kept.
     *
     * @param xs the new value of [xs].
     * @param sm the new value of [sm].
     * @param md the new value of [md].
     * @param lg the new value of [lg].
     * @param density the new value of [density].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        xs: ControlSize = this.xs,
        sm: ControlSize = this.sm,
        md: ControlSize = this.md,
        lg: ControlSize = this.lg,
        density: ControlDensity = this.density,
    ): ControlSizes = ControlSizes(
        xs = xs,
        sm = sm,
        md = md,
        lg = lg,
        density = density,
    )

    override fun equals(other: Any?): Boolean = other is ControlSizes && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ControlSizes(" +
        "xs=$xs, " +
        "sm=$sm, " +
        "md=$md, " +
        "lg=$lg, " +
        "density=$density)"

    private fun values(): List<Any?> = listOf(
        xs,
        sm,
        md,
        lg,
        density,
    )

    /**
     * The sizes that ship with Kiro.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Returns the control sizes of Kiro at the given density. Every height is a whole, even number of density
         * independent pixels, so controls stay sharp and their content stays centered.
         *
         * @param density how tightly the controls are packed.
         * @return the sizes.
         * @since 1.0.0
         */
        public fun from(density: ControlDensity = ControlDensity.Regular): ControlSizes = ControlSizes(
            xs = sized(density = density, height = 24, padding = 8, gap = 4, icon = 12),
            sm = sized(density = density, height = 28, padding = 10, gap = 4, icon = 14),
            md = sized(density = density, height = 32, padding = 10, gap = 6, icon = 16),
            lg = sized(density = density, height = 36, padding = 10, gap = 6, icon = 16),
            density = density,
        )

        private fun sized(density: ControlDensity, height: Int, padding: Int, gap: Int, icon: Int): ControlSize =
            ControlSize(
                height = even(value = height * density.scale),
                padding = even(value = padding * density.scale),
                gap = gap.dp,
                icon = icon.dp,
            )

        private fun even(value: Float): Dp = ((value / 2f).roundToInt() * 2).dp
    }
}
