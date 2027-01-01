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

package com.davils.kiro.platform.terminal.picture

/**
 * The part of a [TerminalPicture] that is shown, in pixels.
 *
 * @property x the left edge.
 * @property y the top edge.
 * @property width how wide the part is.
 * @property height how high the part is.
 * @since 1.0.0
 */
public class PictureCut internal constructor(
    public val x: Int,
    public val y: Int,
    public val width: Int,
    public val height: Int,
) {
    /**
     * Compares all numbers.
     *
     * @param other what to compare with.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is PictureCut && values() == other.values()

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
     * @return the part as text.
     * @since 1.0.0
     */
    override fun toString(): String = "PictureCut(x=$x, y=$y, ${width}x$height)"

    private fun values(): List<Int> = listOf(x, y, width, height)
}
