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

package com.davils.kiro.application.addon.shortcut.overview

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.dialog.DialogStyle
import com.davils.kiro.ui.components.input.InputStyle
import com.davils.kiro.ui.components.kbd.KbdStyle

/**
 * The look and the texts of a [ShortcutOverview].
 *
 * @property dialog the style of the dialog.
 * @property search the style of the search field.
 * @property key the style of the keys.
 * @property groupStyle the text style of the title of a context.
 * @property groupColor the color of the title of a context.
 * @property rowStyle the text style of the title of an action.
 * @property emptyColor the color of the text without a result.
 * @property gap the gap between the parts and between the contexts.
 * @property rowGap the gap between two actions.
 * @property keyGap the gap between the bindings of an action.
 * @property maxHeight the greatest height of the list, which scrolls beyond it.
 * @property title the title of the dialog.
 * @property placeholder the text the empty search field shows.
 * @property globalTitle the title of the actions of the whole application.
 * @property emptyText the text when no action matches.
 * @since 1.0.0
 */
@Immutable
public class ShortcutOverviewStyle(
    public val dialog: DialogStyle,
    public val search: InputStyle,
    public val key: KbdStyle,
    public val groupStyle: TextStyle,
    public val groupColor: Color,
    public val rowStyle: TextStyle,
    public val emptyColor: Color,
    public val gap: Dp,
    public val rowGap: Dp,
    public val keyGap: Dp,
    public val maxHeight: Dp,
    public val title: String,
    public val placeholder: String,
    public val globalTitle: String,
    public val emptyText: String,
) {
    /**
     * Returns a copy of this [ShortcutOverviewStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        dialog: DialogStyle = this.dialog,
        search: InputStyle = this.search,
        key: KbdStyle = this.key,
        groupStyle: TextStyle = this.groupStyle,
        groupColor: Color = this.groupColor,
        rowStyle: TextStyle = this.rowStyle,
        emptyColor: Color = this.emptyColor,
        gap: Dp = this.gap,
        rowGap: Dp = this.rowGap,
        keyGap: Dp = this.keyGap,
        maxHeight: Dp = this.maxHeight,
        title: String = this.title,
        placeholder: String = this.placeholder,
        globalTitle: String = this.globalTitle,
        emptyText: String = this.emptyText,
    ): ShortcutOverviewStyle = ShortcutOverviewStyle(
        dialog = dialog,
        search = search,
        key = key,
        groupStyle = groupStyle,
        groupColor = groupColor,
        rowStyle = rowStyle,
        emptyColor = emptyColor,
        gap = gap,
        rowGap = rowGap,
        keyGap = keyGap,
        maxHeight = maxHeight,
        title = title,
        placeholder = placeholder,
        globalTitle = globalTitle,
        emptyText = emptyText,
    )

    override fun equals(other: Any?): Boolean = other is ShortcutOverviewStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ShortcutOverviewStyle(" +
        "dialog=$dialog, " +
        "search=$search, " +
        "key=$key, " +
        "groupStyle=$groupStyle, " +
        "groupColor=$groupColor, " +
        "rowStyle=$rowStyle, " +
        "emptyColor=$emptyColor, " +
        "gap=$gap, " +
        "rowGap=$rowGap, " +
        "keyGap=$keyGap, " +
        "maxHeight=$maxHeight, " +
        "title=$title, " +
        "placeholder=$placeholder, " +
        "globalTitle=$globalTitle, " +
        "emptyText=$emptyText)"

    private fun values(): List<Any?> = listOf(
        dialog,
        search,
        key,
        groupStyle,
        groupColor,
        rowStyle,
        emptyColor,
        gap,
        rowGap,
        keyGap,
        maxHeight,
        title,
        placeholder,
        globalTitle,
        emptyText,
    )
}
