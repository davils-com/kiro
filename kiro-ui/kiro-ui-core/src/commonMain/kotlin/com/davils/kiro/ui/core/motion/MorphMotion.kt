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
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * How a surface grows out of what opened it, such as a menu out of its button, and shrinks back into it.
 *
 * @property spring the spring the bounds of the surface follow.
 * @property fade how long the content of the surface takes to fade in and out.
 * @property initialScale the scale the surface starts from where what opened it has no bounds to grow from.
 * @since 1.0.0
 */
@Immutable
public class MorphMotion(
    public val spring: MotionSpring = MotionSpring(dampingRatio = 0.86f, stiffness = 380f),
    public val fade: Duration = 120.milliseconds,
    public val initialScale: Float = 0.9f,
) {
    /**
     * Returns a copy of this [MorphMotion] with the given values replaced and every other value kept.
     *
     * @param spring the new value of [spring].
     * @param fade the new value of [fade].
     * @param initialScale the new value of [initialScale].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        spring: MotionSpring = this.spring,
        fade: Duration = this.fade,
        initialScale: Float = this.initialScale,
    ): MorphMotion = MorphMotion(
        spring = spring,
        fade = fade,
        initialScale = initialScale,
    )

    override fun equals(other: Any?): Boolean = other is MorphMotion && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MorphMotion(" +
        "spring=$spring, " +
        "fade=$fade, " +
        "initialScale=$initialScale)"

    private fun values(): List<Any?> = listOf(
        spring,
        fade,
        initialScale,
    )
}
