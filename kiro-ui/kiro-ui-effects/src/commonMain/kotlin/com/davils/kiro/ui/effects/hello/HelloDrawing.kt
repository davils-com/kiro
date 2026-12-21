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

package com.davils.kiro.ui.effects.hello

import androidx.compose.runtime.Immutable

private const val GREETING_WIDTH: Float = 160f
private const val GREETING_HEIGHT: Float = 70f
private const val GREETING: String = "M 8 60 C 18 56, 30 40, 36 22 C 39 12, 36 5, 31 6 C 26 7, 25 16, 25 26 " +
    "C 25 38, 24 50, 22 62 C 26 50, 32 42, 38 42 C 45 42, 44 52, 45 58 C 46 62, 50 63, 54 60 " +
    "C 60 56, 66 50, 67 45 C 68 40, 62 39, 58 43 C 53 48, 53 58, 59 61 C 65 64, 72 58, 77 50 " +
    "C 83 40, 88 26, 88 16 C 88 8, 84 5, 81 7 C 77 10, 77 22, 78 34 C 79 46, 79 56, 84 60 " +
    "C 88 63, 94 58, 98 50 C 104 40, 109 26, 109 16 C 109 8, 105 5, 102 7 C 98 10, 98 22, 99 34 " +
    "C 100 46, 100 56, 105 60 C 109 63, 115 60, 119 52 C 121 46, 126 42, 131 42 " +
    "C 138 42, 141 50, 138 56 C 135 62, 127 63, 124 58 C 121 53, 124 45, 131 43 C 138 41, 146 42, 152 44"

/**
 * What a [HelloEffect] draws: strokes in the path data of SVG, in a box of the given width and height, drawn in order,
 * each from its start to its end.
 *
 * @property width the width of the box the strokes are given in.
 * @property height the height of that box.
 * @property strokes the strokes in the order the pen draws them, each the data of an SVG path.
 * @since 1.0.0
 */
@Immutable
public class HelloDrawing(public val width: Float, public val height: Float, public val strokes: List<String>) {
    /**
     * Returns a copy of this [HelloDrawing] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        width: Float = this.width,
        height: Float = this.height,
        strokes: List<String> = this.strokes,
    ): HelloDrawing = HelloDrawing(width = width, height = height, strokes = strokes)

    override fun equals(other: Any?): Boolean = other is HelloDrawing && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "HelloDrawing(width=$width, height=$height, strokes=${strokes.size})"

    private fun values(): List<Any?> = listOf(width, height, strokes)

    /**
     * Holds the drawings that come with Kiro.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A greeting, "hello" written by hand in one stroke.
         *
         * @since 1.0.0
         */
        public val Greeting: HelloDrawing = HelloDrawing(
            width = GREETING_WIDTH,
            height = GREETING_HEIGHT,
            strokes = listOf(GREETING),
        )
    }
}
