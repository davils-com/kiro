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

package com.davils.kiro.ui.components.docking.style

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of an open tool window in a dock area.
 *
 * @property container the color behind the content.
 * @property headerContainer the color behind the title.
 * @property headerHeight the least height of the row with the title, which grows with the text.
 * @property headerPadding the space beside the title and the buttons.
 * @property headerGap the space between the parts of that row.
 * @property headerLine the line between the title and the content.
 * @property titleStyle the text style of the title.
 * @property titleColor the color of the title.
 * @property controls the look of the buttons beside the title.
 * @property moreIcon the icon of the button with the menu.
 * @property hideIcon the icon of the button that hides the tool window.
 * @property openAnimation the animation with which a tool window slides in from its edge and out again.
 * @since 1.0.0
 */
@Immutable
public class DockPanelStyle(
    public val container: Color,
    public val headerContainer: Color,
    public val headerHeight: Dp,
    public val headerPadding: Dp,
    public val headerGap: Dp,
    public val headerLine: Border,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val controls: ButtonStyle,
    public val moreIcon: IconGraphic,
    public val hideIcon: IconGraphic,
    public val openAnimation: AnimationSpec<Float>,
) {
    /**
     * Copies the values and replaces the given ones.
     *
     * @param container the color behind the content.
     * @param headerContainer the color behind the title.
     * @param headerHeight the least height of the row with the title, which grows with the text.
     * @param headerPadding the space beside the title and the buttons.
     * @param headerGap the space between the parts of that row.
     * @param headerLine the line between the title and the content.
     * @param titleStyle the text style of the title.
     * @param titleColor the color of the title.
     * @param controls the look of the buttons beside the title.
     * @param moreIcon the icon of the button with the menu.
     * @param hideIcon the icon of the button that hides the tool window.
     * @param openAnimation the animation with which a tool window slides in from its edge and out again.
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        headerContainer: Color = this.headerContainer,
        headerHeight: Dp = this.headerHeight,
        headerPadding: Dp = this.headerPadding,
        headerGap: Dp = this.headerGap,
        headerLine: Border = this.headerLine,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        controls: ButtonStyle = this.controls,
        moreIcon: IconGraphic = this.moreIcon,
        hideIcon: IconGraphic = this.hideIcon,
        openAnimation: AnimationSpec<Float> = this.openAnimation,
    ): DockPanelStyle = DockPanelStyle(
        container = container,
        headerContainer = headerContainer,
        headerHeight = headerHeight,
        headerPadding = headerPadding,
        headerGap = headerGap,
        headerLine = headerLine,
        titleStyle = titleStyle,
        titleColor = titleColor,
        controls = controls,
        moreIcon = moreIcon,
        hideIcon = hideIcon,
        openAnimation = openAnimation,
    )

    override fun equals(other: Any?): Boolean = other is DockPanelStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockPanelStyle(" +
        "container=$container, " +
        "headerContainer=$headerContainer, " +
        "headerHeight=$headerHeight, " +
        "headerPadding=$headerPadding, " +
        "headerGap=$headerGap, " +
        "headerLine=$headerLine, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "controls=$controls, " +
        "moreIcon=$moreIcon, " +
        "hideIcon=$hideIcon, " +
        "openAnimation=$openAnimation)"

    private fun values(): List<Any?> = listOf(
        container,
        headerContainer,
        headerHeight,
        headerPadding,
        headerGap,
        headerLine,
        titleStyle,
        titleColor,
        controls,
        moreIcon,
        hideIcon,
        openAnimation,
    )
}
