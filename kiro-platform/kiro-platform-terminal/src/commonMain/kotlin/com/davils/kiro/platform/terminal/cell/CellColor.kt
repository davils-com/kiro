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

package com.davils.kiro.platform.terminal.cell

import kotlin.jvm.JvmInline

private const val INDEXED: Int = 1 shl 24

private const val DIRECT: Int = 2 shl 24

private const val KIND: Int = 0xFF shl 24

private const val VALUE: Int = 0xFF_FFFF

private const val LAST_INDEX: Int = 255

/**
 * The color a program asked for: the default one of the terminal, one of its 256 colors or an exact one.
 *
 * @property bits the packed color, the same for equal colors.
 * @since 1.0.0
 */
@JvmInline
public value class CellColor internal constructor(internal val bits: Int) {
    /**
     * Whether the program left the color to the terminal.
     *
     * @since 1.0.0
     */
    public val isDefault: Boolean get() = bits and KIND == 0

    /**
     * The place among the 256 colors, or `null` for another kind of color.
     *
     * @since 1.0.0
     */
    public val index: Int? get() = (bits and VALUE).takeIf { bits and KIND == INDEXED }

    /**
     * The exact color as `0xRRGGBB`, or `null` for another kind of color.
     *
     * @since 1.0.0
     */
    public val rgb: Int? get() = (bits and VALUE).takeIf { bits and KIND == DIRECT }

    /**
     * Shows the color.
     *
     * @return the color as text.
     * @since 1.0.0
     */
    override fun toString(): String = index?.let { "CellColor($it)" } ?: "CellColor(rgb=${rgb ?: ""})"

    /**
     * Makes colors.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default color of the terminal.
         *
         * @since 1.0.0
         */
        public val Default: CellColor = CellColor(0)

        /**
         * Returns one of the 256 colors.
         *
         * @param index the place, from 0 to 255.
         * @return the color.
         * @throws IllegalArgumentException if there is no such place.
         * @since 1.0.0
         */
        public fun indexed(index: Int): CellColor {
            require(index in 0..LAST_INDEX) { "A terminal has 256 colors" }
            return CellColor(INDEXED or index)
        }

        /**
         * Returns an exact color.
         *
         * @param rgb the color as `0xRRGGBB`.
         * @return the color.
         * @since 1.0.0
         */
        public fun rgb(rgb: Int): CellColor = CellColor(DIRECT or (rgb and VALUE))
    }
}
