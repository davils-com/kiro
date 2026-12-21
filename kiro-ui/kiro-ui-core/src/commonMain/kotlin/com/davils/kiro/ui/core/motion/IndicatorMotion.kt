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

package com.davils.kiro.ui.core.motion

import androidx.compose.runtime.Immutable

/**
 * How the mark of a selection, such as the drop of glass below a tab, glides to the item that was chosen. Its two edges
 * follow springs of their own, so the mark stretches on its way and settles at its goal.
 *
 * @property leading the spring of the edge that moves ahead.
 * @property trailing the spring of the edge that follows.
 * @since 1.0.0
 */
@Immutable
public class IndicatorMotion(
    public val leading: MotionSpring = MotionSpring(dampingRatio = 0.82f, stiffness = 620f),
    public val trailing: MotionSpring = MotionSpring(dampingRatio = 0.9f, stiffness = 210f),
) {
    /**
     * Returns a copy of this [IndicatorMotion] with the given values replaced and every other value kept.
     *
     * @param leading the new value of [leading].
     * @param trailing the new value of [trailing].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(leading: MotionSpring = this.leading, trailing: MotionSpring = this.trailing): IndicatorMotion =
        IndicatorMotion(
            leading = leading,
            trailing = trailing,
        )

    override fun equals(other: Any?): Boolean = other is IndicatorMotion && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "IndicatorMotion(" +
        "leading=$leading, " +
        "trailing=$trailing)"

    private fun values(): List<Any?> = listOf(
        leading,
        trailing,
    )
}
