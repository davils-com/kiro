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

package com.davils.kiro.ui.components.sidebar.search

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.inputgroup.InputGroupStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of a search of a sidebar: of its field and of its hits. The rows of the hits are those of the menu buttons
 * of the sidebar.
 *
 * @property field the look of the field, which is an input group.
 * @property searchIcon the icon in front of the text of the field and of the button that stands for the field while
 * the sidebar is collapsed to its icons.
 * @property clearButton the look of the button that empties the field.
 * @property clearIcon the icon of the button that empties the field.
 * @property clearLabel the spoken label of the button that empties the field.
 * @property match how the characters of a label that match are drawn.
 * @property pathStyle the text style of the path below a label.
 * @property pathColor the color of the path below a label.
 * @property pathSeparator the text between two parts of a path.
 * @property hitPadding the space above and below the texts of a hit.
 * @property gap the space between two hits.
 * @property emptyStyle the text style of the text shown when nothing matches.
 * @property emptyColor the color of the text shown when nothing matches.
 * @property emptyPadding the space around the text shown when nothing matches.
 * @since 1.0.0
 */
@Immutable
public class SidebarSearchStyle(
    public val field: InputGroupStyle,
    public val searchIcon: IconGraphic,
    public val clearButton: ButtonStyle,
    public val clearIcon: IconGraphic,
    public val clearLabel: String,
    public val match: SpanStyle,
    public val pathStyle: TextStyle,
    public val pathColor: Color,
    public val pathSeparator: String,
    public val hitPadding: Dp,
    public val gap: Dp,
    public val emptyStyle: TextStyle,
    public val emptyColor: Color,
    public val emptyPadding: Dp,
) {
    /**
     * Returns a copy of this [SidebarSearchStyle] with the given values replaced and every other value kept.
     *
     * @param field the new value of [field].
     * @param searchIcon the new value of [searchIcon].
     * @param clearButton the new value of [clearButton].
     * @param clearIcon the new value of [clearIcon].
     * @param clearLabel the new value of [clearLabel].
     * @param match the new value of [match].
     * @param pathStyle the new value of [pathStyle].
     * @param pathColor the new value of [pathColor].
     * @param pathSeparator the new value of [pathSeparator].
     * @param hitPadding the new value of [hitPadding].
     * @param gap the new value of [gap].
     * @param emptyStyle the new value of [emptyStyle].
     * @param emptyColor the new value of [emptyColor].
     * @param emptyPadding the new value of [emptyPadding].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        field: InputGroupStyle = this.field,
        searchIcon: IconGraphic = this.searchIcon,
        clearButton: ButtonStyle = this.clearButton,
        clearIcon: IconGraphic = this.clearIcon,
        clearLabel: String = this.clearLabel,
        match: SpanStyle = this.match,
        pathStyle: TextStyle = this.pathStyle,
        pathColor: Color = this.pathColor,
        pathSeparator: String = this.pathSeparator,
        hitPadding: Dp = this.hitPadding,
        gap: Dp = this.gap,
        emptyStyle: TextStyle = this.emptyStyle,
        emptyColor: Color = this.emptyColor,
        emptyPadding: Dp = this.emptyPadding,
    ): SidebarSearchStyle = SidebarSearchStyle(
        field = field,
        searchIcon = searchIcon,
        clearButton = clearButton,
        clearIcon = clearIcon,
        clearLabel = clearLabel,
        match = match,
        pathStyle = pathStyle,
        pathColor = pathColor,
        pathSeparator = pathSeparator,
        hitPadding = hitPadding,
        gap = gap,
        emptyStyle = emptyStyle,
        emptyColor = emptyColor,
        emptyPadding = emptyPadding,
    )

    override fun equals(other: Any?): Boolean = other is SidebarSearchStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SidebarSearchStyle(" +
        "field=$field, " +
        "searchIcon=$searchIcon, " +
        "clearButton=$clearButton, " +
        "clearIcon=$clearIcon, " +
        "clearLabel=$clearLabel, " +
        "match=$match, " +
        "pathStyle=$pathStyle, " +
        "pathColor=$pathColor, " +
        "pathSeparator=$pathSeparator, " +
        "hitPadding=$hitPadding, " +
        "gap=$gap, " +
        "emptyStyle=$emptyStyle, " +
        "emptyColor=$emptyColor, " +
        "emptyPadding=$emptyPadding)"

    private fun values(): List<Any?> = listOf(
        field,
        searchIcon,
        clearButton,
        clearIcon,
        clearLabel,
        match,
        pathStyle,
        pathColor,
        pathSeparator,
        hitPadding,
        gap,
        emptyStyle,
        emptyColor,
        emptyPadding,
    )
}
