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

package com.davils.kiro.ui.effects.animatedtooltip

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/**
 * The look, the motion and the texts of an [AnimatedTooltip].
 *
 * @property gap the space between the avatar and its name tag.
 * @property tagColor the color of the name tag.
 * @property tagContentColor the color of the texts of the name tag.
 * @property tagShape the shape of the name tag.
 * @property tagPadding the padding inside the name tag.
 * @property nameStyle the text style of the name.
 * @property descriptionStyle the text style of the description below the name.
 * @property lean the angle in degrees the name tag leans by while the pointer is at an edge of its avatar.
 * @property initialScale the scale the name tag grows from when it appears.
 * @property rise the distance the name tag rises by when it appears.
 * @property entrance the animation of the name tag when it appears.
 * @property person the label a screen reader hears for an avatar, from the name and the description of the person.
 * @since 1.0.0
 */
@Immutable
public class AnimatedTooltipStyle(
    public val gap: Dp,
    public val tagColor: Color,
    public val tagContentColor: Color,
    public val tagShape: Shape,
    public val tagPadding: PaddingValues,
    public val nameStyle: TextStyle,
    public val descriptionStyle: TextStyle,
    public val lean: Float,
    public val initialScale: Float,
    public val rise: Dp,
    public val entrance: AnimationSpec<Float>,
    public val person: (name: String, description: String) -> String,
) {
    /**
     * Returns a copy of this [AnimatedTooltipStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        tagColor: Color = this.tagColor,
        tagContentColor: Color = this.tagContentColor,
        tagShape: Shape = this.tagShape,
        tagPadding: PaddingValues = this.tagPadding,
        nameStyle: TextStyle = this.nameStyle,
        descriptionStyle: TextStyle = this.descriptionStyle,
        lean: Float = this.lean,
        initialScale: Float = this.initialScale,
        rise: Dp = this.rise,
        entrance: AnimationSpec<Float> = this.entrance,
        person: (name: String, description: String) -> String = this.person,
    ): AnimatedTooltipStyle = AnimatedTooltipStyle(
        gap = gap,
        tagColor = tagColor,
        tagContentColor = tagContentColor,
        tagShape = tagShape,
        tagPadding = tagPadding,
        nameStyle = nameStyle,
        descriptionStyle = descriptionStyle,
        lean = lean,
        initialScale = initialScale,
        rise = rise,
        entrance = entrance,
        person = person,
    )

    override fun equals(other: Any?): Boolean = other is AnimatedTooltipStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AnimatedTooltipStyle(" +
        "gap=$gap, " +
        "tagColor=$tagColor, " +
        "tagContentColor=$tagContentColor, " +
        "tagShape=$tagShape, " +
        "tagPadding=$tagPadding, " +
        "nameStyle=$nameStyle, " +
        "descriptionStyle=$descriptionStyle, " +
        "lean=$lean, " +
        "initialScale=$initialScale, " +
        "rise=$rise, " +
        "entrance=$entrance, " +
        "person=$person)"

    private fun values(): List<Any?> = listOf(
        gap,
        tagColor,
        tagContentColor,
        tagShape,
        tagPadding,
        nameStyle,
        descriptionStyle,
        lean,
        initialScale,
        rise,
        entrance,
        person,
    )
}
