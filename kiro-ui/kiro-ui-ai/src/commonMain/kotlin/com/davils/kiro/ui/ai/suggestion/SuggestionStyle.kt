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

package com.davils.kiro.ui.ai.suggestion

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle

/**
 * The look of a [Suggestion] and of the row of [Suggestions].
 *
 * @property button the look of one pill.
 * @property gap the space between two pills in a row.
 * @property padding the space around the pills inside the row, which keeps their focus rings visible while it scrolls.
 * @since 1.0.0
 */
@Immutable
public class SuggestionStyle(
    public val button: ButtonStyle,
    public val gap: Dp,
    public val padding: Dp,
) {
    /**
     * Returns a copy of this [SuggestionStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        button: ButtonStyle = this.button,
        gap: Dp = this.gap,
        padding: Dp = this.padding,
    ): SuggestionStyle = SuggestionStyle(
        button = button,
        gap = gap,
        padding = padding,
    )

    override fun equals(other: Any?): Boolean = other is SuggestionStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SuggestionStyle(" +
        "button=$button, " +
        "gap=$gap, " +
        "padding=$padding)"

    private fun values(): List<Any?> = listOf(
        button,
        gap,
        padding,
    )
}
