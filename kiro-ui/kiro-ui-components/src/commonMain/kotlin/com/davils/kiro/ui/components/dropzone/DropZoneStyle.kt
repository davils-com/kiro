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

package com.davils.kiro.ui.components.dropzone

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The style of a [DropZone] and of its parts.
 *
 * @property shape the shape of the area.
 * @property idle the colors while nothing is dragged.
 * @property hovered the colors while the pointer rests on an area that opens a choice when it is clicked.
 * @property active the colors while a content the area takes is dragged over the window.
 * @property over the colors while that content is over the area.
 * @property refused the colors after a content was refused.
 * @property colorAnimation the animation between these colors.
 * @property outlineWidth the width of the dashed outline.
 * @property dash the length of its dashes and of the gaps between them.
 * @property ring the ring around the area while it has a visible focus.
 * @property minHeight the smallest height of the area.
 * @property padding the padding inside the area.
 * @property gap the space between the parts of the area.
 * @property idleIcon the icon of the area.
 * @property refusedIcon the icon after a content was refused.
 * @property iconSize the size of the icon.
 * @property titleStyle the text style of the title.
 * @property descriptionStyle the text style of the description.
 * @property descriptionColor the color of the description.
 * @property disabledAlpha the opacity of a disabled area.
 * @property refusedDuration how long the area shows that it refused a content.
 * @property title the title while nothing is over the area.
 * @property overTitle the title while a content is over the area.
 * @property refusedTitle the title after a content was refused.
 * @property description the description of an area without a choice.
 * @property browseDescription the description of an area that opens a choice when it is clicked.
 * @property pasteLabel the name of the action that pastes the clipboard, for a screen reader.
 * @since 1.0.0
 */
@Immutable
public class DropZoneStyle(
    public val shape: Shape,
    public val idle: DropZoneColors,
    public val hovered: DropZoneColors,
    public val active: DropZoneColors,
    public val over: DropZoneColors,
    public val refused: DropZoneColors,
    public val colorAnimation: AnimationSpec<Color>,
    public val outlineWidth: Dp,
    public val dash: Dp,
    public val ring: Border,
    public val minHeight: Dp,
    public val padding: Dp,
    public val gap: Dp,
    public val idleIcon: IconGraphic,
    public val refusedIcon: IconGraphic,
    public val iconSize: Dp,
    public val titleStyle: TextStyle,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val disabledAlpha: Float,
    public val refusedDuration: Duration,
    public val title: String,
    public val overTitle: String,
    public val refusedTitle: String,
    public val description: String,
    public val browseDescription: String,
    public val pasteLabel: String,
) {
    /**
     * Returns a copy of this [DropZoneStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        idle: DropZoneColors = this.idle,
        hovered: DropZoneColors = this.hovered,
        active: DropZoneColors = this.active,
        over: DropZoneColors = this.over,
        refused: DropZoneColors = this.refused,
        colorAnimation: AnimationSpec<Color> = this.colorAnimation,
        outlineWidth: Dp = this.outlineWidth,
        dash: Dp = this.dash,
        ring: Border = this.ring,
        minHeight: Dp = this.minHeight,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        idleIcon: IconGraphic = this.idleIcon,
        refusedIcon: IconGraphic = this.refusedIcon,
        iconSize: Dp = this.iconSize,
        titleStyle: TextStyle = this.titleStyle,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        disabledAlpha: Float = this.disabledAlpha,
        refusedDuration: Duration = this.refusedDuration,
        title: String = this.title,
        overTitle: String = this.overTitle,
        refusedTitle: String = this.refusedTitle,
        description: String = this.description,
        browseDescription: String = this.browseDescription,
        pasteLabel: String = this.pasteLabel,
    ): DropZoneStyle = DropZoneStyle(
        shape = shape,
        idle = idle,
        hovered = hovered,
        active = active,
        over = over,
        refused = refused,
        colorAnimation = colorAnimation,
        outlineWidth = outlineWidth,
        dash = dash,
        ring = ring,
        minHeight = minHeight,
        padding = padding,
        gap = gap,
        idleIcon = idleIcon,
        refusedIcon = refusedIcon,
        iconSize = iconSize,
        titleStyle = titleStyle,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        disabledAlpha = disabledAlpha,
        refusedDuration = refusedDuration,
        title = title,
        overTitle = overTitle,
        refusedTitle = refusedTitle,
        description = description,
        browseDescription = browseDescription,
        pasteLabel = pasteLabel,
    )

    override fun equals(other: Any?): Boolean = other is DropZoneStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DropZoneStyle(" +
        "shape=$shape, " +
        "idle=$idle, " +
        "hovered=$hovered, " +
        "active=$active, " +
        "over=$over, " +
        "refused=$refused, " +
        "colorAnimation=$colorAnimation, " +
        "outlineWidth=$outlineWidth, " +
        "dash=$dash, " +
        "ring=$ring, " +
        "minHeight=$minHeight, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "idleIcon=$idleIcon, " +
        "refusedIcon=$refusedIcon, " +
        "iconSize=$iconSize, " +
        "titleStyle=$titleStyle, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "disabledAlpha=$disabledAlpha, " +
        "refusedDuration=$refusedDuration, " +
        "title=$title, " +
        "overTitle=$overTitle, " +
        "refusedTitle=$refusedTitle, " +
        "description=$description, " +
        "browseDescription=$browseDescription, " +
        "pasteLabel=$pasteLabel)"

    private fun values(): List<Any?> = listOf(
        shape,
        idle,
        hovered,
        active,
        over,
        refused,
        colorAnimation,
        outlineWidth,
        dash,
        ring,
        minHeight,
        padding,
        gap,
        idleIcon,
        refusedIcon,
        iconSize,
        titleStyle,
        descriptionStyle,
        descriptionColor,
        disabledAlpha,
        refusedDuration,
        title,
        overTitle,
        refusedTitle,
        description,
        browseDescription,
        pasteLabel,
    )
}
