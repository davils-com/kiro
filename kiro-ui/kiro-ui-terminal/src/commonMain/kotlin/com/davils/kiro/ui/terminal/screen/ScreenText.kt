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

package com.davils.kiro.ui.terminal.screen

import androidx.compose.runtime.Immutable

/**
 * A text on a [TerminalScreen] that has another size than the lines. The cells below it belong to the lines, which give
 * them their background.
 *
 * @property text the text, which takes one line. It gets narrower when it is wider than its area.
 * @property scale how large the text is, where 1 is the size of the lines.
 * @property area the cells the text fills.
 * @property rows the lines that show it.
 * @property columns the columns that show it.
 * @property look how the text is written. Its background is not drawn.
 * @property across where a text smaller than its area lies, from 0 at the left to 1 at the right.
 * @property down where a text smaller than its area lies, from 0 at the top to 1 at the bottom.
 * @constructor Creates a text.
 * @throws IllegalArgumentException if the scale is not positive, or the text lies outside its area.
 * @since 1.0.0
 */
@Immutable
public class ScreenText(
    public val text: String,
    public val scale: Float,
    public val area: ScreenArea,
    public val rows: IntRange,
    public val columns: IntRange,
    public val look: CellLook = CellLook.Default,
    public val across: Float = 0f,
    public val down: Float = 0f,
) {
    init {
        require(scale > 0) { "A text has a size" }
        require(across in 0f..1f && down in 0f..1f) { "A text lies inside its area" }
    }

    override fun equals(other: Any?): Boolean = other is ScreenText && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "ScreenText(scale=$scale, area=$area, rows=$rows, columns=$columns, look=$look, across=$across, down=$down)"

    private fun values(): List<Any> = listOf(text, scale, area, rows, columns, look, across, down)
}
