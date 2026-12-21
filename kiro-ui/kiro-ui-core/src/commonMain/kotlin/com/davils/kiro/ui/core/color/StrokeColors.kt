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

package com.davils.kiro.ui.core.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colors of the lines of a theme.
 *
 * @property hairline the color of fine lines inside content, such as grid lines and dividers.
 * @property default the color of borders and separators.
 * @property strong the color of a border that has to stand out, such as the border of a hovered control.
 * @property field the color of the border of an input control, which has to be told apart from its surface.
 * @property focus the color of the focus ring.
 * @since 1.0.0
 */
@Immutable
public class StrokeColors(
    public val hairline: Color,
    public val default: Color,
    public val strong: Color,
    public val field: Color,
    public val focus: Color,
) {
    /**
     * Returns a copy of this [StrokeColors] with the given values replaced and every other value kept.
     *
     * @param hairline the new value of [hairline].
     * @param default the new value of [default].
     * @param strong the new value of [strong].
     * @param field the new value of [field].
     * @param focus the new value of [focus].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        hairline: Color = this.hairline,
        default: Color = this.default,
        strong: Color = this.strong,
        field: Color = this.field,
        focus: Color = this.focus,
    ): StrokeColors = StrokeColors(
        hairline = hairline,
        default = default,
        strong = strong,
        field = field,
        focus = focus,
    )

    override fun equals(other: Any?): Boolean = other is StrokeColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "StrokeColors(" +
        "hairline=$hairline, " +
        "default=$default, " +
        "strong=$strong, " +
        "field=$field, " +
        "focus=$focus)"

    private fun values(): List<Any?> = listOf(
        hairline,
        default,
        strong,
        field,
        focus,
    )
}
