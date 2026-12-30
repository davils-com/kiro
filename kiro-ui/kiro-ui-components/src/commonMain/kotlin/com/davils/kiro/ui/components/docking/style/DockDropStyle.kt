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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a dock area while a view is dragged over it.
 *
 * @property container the color over the place the view would take.
 * @property border the border of that place.
 * @property shape the shape of that place.
 * @property stripContainer the color of the places at the edges at which a stripe would appear.
 * @property line the line between two tabs or icons at which the view would be put.
 * @property rim how near an edge of the area the pointer must be to split the whole area.
 * @property strip the thickness of the places at the edges at which a stripe would appear.
 * @property ghost the look of the name of the view that follows the pointer.
 * @property ghostTextStyle the text style of that name.
 * @property ghostOffset the space between the pointer and that name.
 * @property animation the animation of the place from one to the next.
 * @since 1.0.0
 */
@Immutable
public class DockDropStyle(
    public val container: Color,
    public val border: Border,
    public val shape: Shape,
    public val stripContainer: Color,
    public val line: Border,
    public val rim: Dp,
    public val strip: Dp,
    public val ghost: PanelStyle,
    public val ghostTextStyle: TextStyle,
    public val ghostOffset: Dp,
    public val animation: AnimationSpec<Rect>,
) {
    /**
     * Copies the values and replaces the given ones.
     *
     * @param container the color over the place the view would take.
     * @param border the border of that place.
     * @param shape the shape of that place.
     * @param stripContainer the color of the places at the edges at which a stripe would appear.
     * @param line the line between two tabs or icons at which the view would be put.
     * @param rim how near an edge of the area the pointer must be to split the whole area.
     * @param strip the thickness of the places at the edges at which a stripe would appear.
     * @param ghost the look of the name of the view that follows the pointer.
     * @param ghostTextStyle the text style of that name.
     * @param ghostOffset the space between the pointer and that name.
     * @param animation the animation of the place from one to the next.
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        border: Border = this.border,
        shape: Shape = this.shape,
        stripContainer: Color = this.stripContainer,
        line: Border = this.line,
        rim: Dp = this.rim,
        strip: Dp = this.strip,
        ghost: PanelStyle = this.ghost,
        ghostTextStyle: TextStyle = this.ghostTextStyle,
        ghostOffset: Dp = this.ghostOffset,
        animation: AnimationSpec<Rect> = this.animation,
    ): DockDropStyle = DockDropStyle(
        container = container,
        border = border,
        shape = shape,
        stripContainer = stripContainer,
        line = line,
        rim = rim,
        strip = strip,
        ghost = ghost,
        ghostTextStyle = ghostTextStyle,
        ghostOffset = ghostOffset,
        animation = animation,
    )

    override fun equals(other: Any?): Boolean = other is DockDropStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockDropStyle(" +
        "container=$container, " +
        "border=$border, " +
        "shape=$shape, " +
        "stripContainer=$stripContainer, " +
        "line=$line, " +
        "rim=$rim, " +
        "strip=$strip, " +
        "ghost=$ghost, " +
        "ghostTextStyle=$ghostTextStyle, " +
        "ghostOffset=$ghostOffset, " +
        "animation=$animation)"

    private fun values(): List<Any?> = listOf(
        container,
        border,
        shape,
        stripContainer,
        line,
        rim,
        strip,
        ghost,
        ghostTextStyle,
        ghostOffset,
        animation,
    )
}
