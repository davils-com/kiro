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

package com.davils.kiro.ui.ai.sources

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.disclosure.DisclosureStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of [Sources].
 *
 * @property disclosure the look of the header that shows or hides the sources and of the motion of the list.
 * @property icon the icon at the start of the header.
 * @property iconSize the size of the icons of the header and of the sources, which grows with the text.
 * @property titleStyle the text style of the header.
 * @property title the text of the header for the number of sources.
 * @property linkIcon the icon in front of each source.
 * @property linkStyle the text style of the title of a source.
 * @property linkColor the color of the title and the icon of a source.
 * @property isUnderlinedOnHover whether the title of a source is underlined while the pointer is over it.
 * @property addressStyle the text style of the address of a source.
 * @property addressColor the color of the address of a source.
 * @property linkGap the space between the icon and the texts of a source.
 * @property listGap the space between two sources.
 * @property indent the space in front of the list, which lines the sources up with the text of the header.
 * @property focusShape the shape of the outline around a source while it has the keyboard focus.
 * @since 1.0.0
 */
@Immutable
public class SourcesStyle(
    public val disclosure: DisclosureStyle,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val titleStyle: TextStyle,
    public val title: (count: Int) -> String,
    public val linkIcon: IconGraphic,
    public val linkStyle: TextStyle,
    public val linkColor: Color,
    public val isUnderlinedOnHover: Boolean,
    public val addressStyle: TextStyle,
    public val addressColor: Color,
    public val linkGap: Dp,
    public val listGap: Dp,
    public val indent: Dp,
    public val focusShape: Shape,
) {
    /**
     * Returns a copy of this [SourcesStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        disclosure: DisclosureStyle = this.disclosure,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        titleStyle: TextStyle = this.titleStyle,
        title: (count: Int) -> String = this.title,
        linkIcon: IconGraphic = this.linkIcon,
        linkStyle: TextStyle = this.linkStyle,
        linkColor: Color = this.linkColor,
        isUnderlinedOnHover: Boolean = this.isUnderlinedOnHover,
        addressStyle: TextStyle = this.addressStyle,
        addressColor: Color = this.addressColor,
        linkGap: Dp = this.linkGap,
        listGap: Dp = this.listGap,
        indent: Dp = this.indent,
        focusShape: Shape = this.focusShape,
    ): SourcesStyle = SourcesStyle(
        disclosure = disclosure,
        icon = icon,
        iconSize = iconSize,
        titleStyle = titleStyle,
        title = title,
        linkIcon = linkIcon,
        linkStyle = linkStyle,
        linkColor = linkColor,
        isUnderlinedOnHover = isUnderlinedOnHover,
        addressStyle = addressStyle,
        addressColor = addressColor,
        linkGap = linkGap,
        listGap = listGap,
        indent = indent,
        focusShape = focusShape,
    )

    override fun equals(other: Any?): Boolean = other is SourcesStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SourcesStyle(" +
        "disclosure=$disclosure, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "titleStyle=$titleStyle, " +
        "title=$title, " +
        "linkIcon=$linkIcon, " +
        "linkStyle=$linkStyle, " +
        "linkColor=$linkColor, " +
        "isUnderlinedOnHover=$isUnderlinedOnHover, " +
        "addressStyle=$addressStyle, " +
        "addressColor=$addressColor, " +
        "linkGap=$linkGap, " +
        "listGap=$listGap, " +
        "indent=$indent, " +
        "focusShape=$focusShape)"

    private fun values(): List<Any?> = listOf(
        disclosure,
        icon,
        iconSize,
        titleStyle,
        title,
        linkIcon,
        linkStyle,
        linkColor,
        isUnderlinedOnHover,
        addressStyle,
        addressColor,
        linkGap,
        listGap,
        indent,
        focusShape,
    )
}
