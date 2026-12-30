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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.tooltip.TooltipStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look of the stripes at the edges of a dock area, whose icons open the tool windows.
 *
 * @property container the color of a stripe.
 * @property line the line between a stripe and the area.
 * @property padding the space around the icons.
 * @property gap the space between two icons.
 * @property buttonSize the width and the height of the field around an icon, which grow with the text.
 * @property buttonShape the shape of that field.
 * @property iconSize the size of an icon.
 * @property colors the colors of an icon and its field by their state; selected while its tool window is open.
 * @property ringWidth the width of the ring around an icon with the focus of the keyboard.
 * @property tooltip the look of the name that appears beside an icon.
 * @property more the look of the button behind the icons, whose menu says which icons the stripe shows.
 * @property moreIcon the icon of that button.
 * @property colorAnimation the animation of the colors between two states.
 * @since 1.0.0
 */
@Immutable
public class DockStripeStyle(
    public val container: Color,
    public val line: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val buttonSize: Dp,
    public val buttonShape: Shape,
    public val iconSize: Dp,
    public val colors: StateColors,
    public val ringWidth: Dp,
    public val tooltip: TooltipStyle,
    public val more: ButtonStyle,
    public val moreIcon: IconGraphic,
    public val colorAnimation: AnimationSpec<Color>,
) {
    /**
     * Copies the values and replaces the given ones.
     *
     * @param container the color of a stripe.
     * @param line the line between a stripe and the area.
     * @param padding the space around the icons.
     * @param gap the space between two icons.
     * @param buttonSize the width and the height of the field around an icon, which grow with the text.
     * @param buttonShape the shape of that field.
     * @param iconSize the size of an icon.
     * @param colors the colors of an icon and its field by their state; selected while its tool window is open.
     * @param ringWidth the width of the ring around an icon with the focus of the keyboard.
     * @param tooltip the look of the name that appears beside an icon.
     * @param more the look of the button behind the icons, whose menu says which icons the stripe shows.
     * @param moreIcon the icon of that button.
     * @param colorAnimation the animation of the colors between two states.
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        line: Border = this.line,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        buttonSize: Dp = this.buttonSize,
        buttonShape: Shape = this.buttonShape,
        iconSize: Dp = this.iconSize,
        colors: StateColors = this.colors,
        ringWidth: Dp = this.ringWidth,
        tooltip: TooltipStyle = this.tooltip,
        more: ButtonStyle = this.more,
        moreIcon: IconGraphic = this.moreIcon,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
    ): DockStripeStyle = DockStripeStyle(
        container = container,
        line = line,
        padding = padding,
        gap = gap,
        buttonSize = buttonSize,
        buttonShape = buttonShape,
        iconSize = iconSize,
        colors = colors,
        ringWidth = ringWidth,
        tooltip = tooltip,
        more = more,
        moreIcon = moreIcon,
        colorAnimation = colorAnimation,
    )

    override fun equals(other: Any?): Boolean = other is DockStripeStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockStripeStyle(" +
        "container=$container, " +
        "line=$line, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "buttonSize=$buttonSize, " +
        "buttonShape=$buttonShape, " +
        "iconSize=$iconSize, " +
        "colors=$colors, " +
        "ringWidth=$ringWidth, " +
        "tooltip=$tooltip, " +
        "more=$more, " +
        "moreIcon=$moreIcon, " +
        "colorAnimation=$colorAnimation)"

    private fun values(): List<Any?> = listOf(
        container,
        line,
        padding,
        gap,
        buttonSize,
        buttonShape,
        iconSize,
        colors,
        ringWidth,
        tooltip,
        more,
        moreIcon,
        colorAnimation,
    )
}
