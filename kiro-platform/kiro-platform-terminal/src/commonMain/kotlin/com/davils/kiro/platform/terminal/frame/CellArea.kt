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

package com.davils.kiro.platform.terminal.frame

/**
 * A rectangle in a [TerminalFrame], counted in cells from its top left. It may reach out of the frame.
 *
 * @property left the left edge.
 * @property top the top edge.
 * @property width how wide it is.
 * @property height how high it is.
 * @since 1.0.0
 */
public class CellArea internal constructor(
    public val left: Float,
    public val top: Float,
    public val width: Float,
    public val height: Float,
) {
    /**
     * Compares all numbers.
     *
     * @param other what to compare with.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is CellArea && values() == other.values()

    /**
     * Returns the hash of all numbers.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the numbers.
     *
     * @return the rectangle as text.
     * @since 1.0.0
     */
    override fun toString(): String = "CellArea(left=$left, top=$top, ${width}x$height)"

    private fun values(): List<Float> = listOf(left, top, width, height)
}
