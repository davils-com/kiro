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

package com.davils.kiro.ui.components.hint

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.kbd.KbdStyle
import com.davils.kiro.ui.components.tooltip.TooltipStyle

/**
 * The look and the spoken text of a [Hint].
 *
 * @property bubble the look of the note: its colors, its shape, its paddings, the text style, the gap between the text
 * and the shortcut, the arrow and the delays.
 * @property keys the look of the keys of the shortcut.
 * @property description the text a screen reader says when the keyboard reaches the trigger, from the text of the hint
 * and the keys of its shortcut.
 * @since 1.0.0
 */
@Immutable
public class HintStyle(
    public val bubble: TooltipStyle,
    public val keys: KbdStyle,
    public val description: (text: String, keys: List<String>) -> String,
) {
    /**
     * Returns a copy of this [HintStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        bubble: TooltipStyle = this.bubble,
        keys: KbdStyle = this.keys,
        description: (text: String, keys: List<String>) -> String = this.description,
    ): HintStyle = HintStyle(
        bubble = bubble,
        keys = keys,
        description = description,
    )

    override fun equals(other: Any?): Boolean = other is HintStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "HintStyle(" +
        "bubble=$bubble, " +
        "keys=$keys, " +
        "description=$description)"

    private fun values(): List<Any?> = listOf(
        bubble,
        keys,
        description,
    )
}
