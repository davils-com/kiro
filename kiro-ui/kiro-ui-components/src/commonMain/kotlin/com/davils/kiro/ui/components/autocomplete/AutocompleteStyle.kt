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

package com.davils.kiro.ui.components.autocomplete

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.inputgroup.InputGroupStyle
import com.davils.kiro.ui.components.menu.MenuStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of an [Autocomplete].
 *
 * @property group the look of the field, which is an input group.
 * @property clearButton the look of the button that empties the field.
 * @property clearIcon the icon of the button that empties the field.
 * @property clearLabel the spoken label of the button that empties the field.
 * @property menu the look of the panel of suggestions and of its rows.
 * @property sideOffset the space between the field and the panel of suggestions.
 * @property listMaxHeight the largest height of the list of suggestions, which scrolls beyond it.
 * @property emptyTextStyle the text style of the text shown when no suggestion matches.
 * @property emptyColor the color of the text shown when no suggestion matches.
 * @property emptyPadding the space above and below the text shown when no suggestion matches.
 * @since 1.0.0
 */
@Immutable
public class AutocompleteStyle(
    public val group: InputGroupStyle,
    public val clearButton: ButtonStyle,
    public val clearIcon: IconGraphic,
    public val clearLabel: String,
    public val menu: MenuStyle,
    public val sideOffset: Dp,
    public val listMaxHeight: Dp,
    public val emptyTextStyle: TextStyle,
    public val emptyColor: Color,
    public val emptyPadding: Dp,
) {
    /**
     * Returns a copy of this [AutocompleteStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        group: InputGroupStyle = this.group,
        clearButton: ButtonStyle = this.clearButton,
        clearIcon: IconGraphic = this.clearIcon,
        clearLabel: String = this.clearLabel,
        menu: MenuStyle = this.menu,
        sideOffset: Dp = this.sideOffset,
        listMaxHeight: Dp = this.listMaxHeight,
        emptyTextStyle: TextStyle = this.emptyTextStyle,
        emptyColor: Color = this.emptyColor,
        emptyPadding: Dp = this.emptyPadding,
    ): AutocompleteStyle = AutocompleteStyle(
        group = group,
        clearButton = clearButton,
        clearIcon = clearIcon,
        clearLabel = clearLabel,
        menu = menu,
        sideOffset = sideOffset,
        listMaxHeight = listMaxHeight,
        emptyTextStyle = emptyTextStyle,
        emptyColor = emptyColor,
        emptyPadding = emptyPadding,
    )

    override fun equals(other: Any?): Boolean = other is AutocompleteStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AutocompleteStyle(" +
        "group=$group, " +
        "clearButton=$clearButton, " +
        "clearIcon=$clearIcon, " +
        "clearLabel=$clearLabel, " +
        "menu=$menu, " +
        "sideOffset=$sideOffset, " +
        "listMaxHeight=$listMaxHeight, " +
        "emptyTextStyle=$emptyTextStyle, " +
        "emptyColor=$emptyColor, " +
        "emptyPadding=$emptyPadding)"

    private fun values(): List<Any?> = listOf(
        group,
        clearButton,
        clearIcon,
        clearLabel,
        menu,
        sideOffset,
        listMaxHeight,
        emptyTextStyle,
        emptyColor,
        emptyPadding,
    )
}
