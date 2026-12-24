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

package com.davils.kiro.ui.math.formula

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/**
 * The look of a [Formula].
 *
 * @property color the color of the signs and the lines.
 * @property textStyle the type of the words in a formula; its size is the size of the signs.
 * @property sourceStyle the type of the source of a formula that cannot be read.
 * @property label the spoken name of a formula in Markdown that is wider than its page, where the Tab key stops.
 * @since 1.0.0
 */
@Immutable
public class FormulaStyle(
    public val color: Color,
    public val textStyle: TextStyle,
    public val sourceStyle: TextStyle,
    public val label: String,
) {
    /**
     * Returns a copy of this [FormulaStyle] with the given values replaced and every other value kept.
     *
     * @param color the new value of [color].
     * @param textStyle the new value of [textStyle].
     * @param sourceStyle the new value of [sourceStyle].
     * @param label the new value of [label].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        color: Color = this.color,
        textStyle: TextStyle = this.textStyle,
        sourceStyle: TextStyle = this.sourceStyle,
        label: String = this.label,
    ): FormulaStyle = FormulaStyle(
        color = color,
        textStyle = textStyle,
        sourceStyle = sourceStyle,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is FormulaStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "FormulaStyle(" +
        "color=$color, " +
        "textStyle=$textStyle, " +
        "sourceStyle=$sourceStyle, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        color,
        textStyle,
        sourceStyle,
        label,
    )
}
