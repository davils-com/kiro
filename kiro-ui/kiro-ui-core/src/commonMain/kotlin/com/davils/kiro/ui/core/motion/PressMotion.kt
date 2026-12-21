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
 * How a control gives way while it is held down: it shrinks a little and springs back when it is let go.
 *
 * @property scale the scale of the control while it is held down.
 * @property spring the spring the control follows.
 * @since 1.0.0
 */
@Immutable
public class PressMotion(
    public val scale: Float = 0.97f,
    public val spring: MotionSpring = MotionSpring(dampingRatio = 0.62f, stiffness = 720f),
) {
    /**
     * Returns a copy of this [PressMotion] with the given values replaced and every other value kept.
     *
     * @param scale the new value of [scale].
     * @param spring the new value of [spring].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(scale: Float = this.scale, spring: MotionSpring = this.spring): PressMotion = PressMotion(
        scale = scale,
        spring = spring,
    )

    override fun equals(other: Any?): Boolean = other is PressMotion && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PressMotion(" +
        "scale=$scale, " +
        "spring=$spring)"

    private fun values(): List<Any?> = listOf(
        scale,
        spring,
    )
}
