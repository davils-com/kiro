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

package com.davils.kiro.ui.diagram.view

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

/**
 * The distances in a diagram.
 *
 * @property padding the distance between a shape and its text.
 * @property gap the distance between shapes beside each other.
 * @property levelGap the distance between a shape and the next one along its links.
 * @property labelWidth the width at which a text breaks into another line.
 * @since 1.0.0
 */
@Immutable
public class DiagramSpacing(
    public val padding: Dp,
    public val gap: Dp,
    public val levelGap: Dp,
    public val labelWidth: Dp,
) {
    /**
     * Returns a copy of this [DiagramSpacing] with the given values replaced and every other value kept.
     *
     * @param padding the new value of [padding].
     * @param gap the new value of [gap].
     * @param levelGap the new value of [levelGap].
     * @param labelWidth the new value of [labelWidth].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        levelGap: Dp = this.levelGap,
        labelWidth: Dp = this.labelWidth,
    ): DiagramSpacing = DiagramSpacing(
        padding = padding,
        gap = gap,
        levelGap = levelGap,
        labelWidth = labelWidth,
    )

    override fun equals(other: Any?): Boolean = other is DiagramSpacing && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DiagramSpacing(" +
        "padding=$padding, " +
        "gap=$gap, " +
        "levelGap=$levelGap, " +
        "labelWidth=$labelWidth)"

    private fun values(): List<Any?> = listOf(
        padding,
        gap,
        levelGap,
        labelWidth,
    )
}
