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

package com.davils.kiro.ui.ai.generatedimage

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.skeleton.SkeletonStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [GeneratedImage].
 *
 * @property shape the shape the picture is cut to.
 * @property border the hairline around the picture.
 * @property placeholderColor the color behind the picture, seen while it loads and around a picture that does not fill
 * its frame.
 * @property aspectRatio the ratio of width to height of the frame while no picture with a size of its own is shown.
 * @property skeleton the look of the placeholder that moves while the picture is generated.
 * @property loadingIcon the icon in the middle of the placeholder.
 * @property loadingIconSize the size of the icon of the placeholder, which grows with the text.
 * @property loadingColor the color of the icon and the text of the placeholder.
 * @property loadingText the text of the placeholder, which a screen reader says when the generation starts.
 * @property loadingTextStyle the text style of the text of the placeholder.
 * @property loadingGap the space between the icon and the text of the placeholder.
 * @property actionsGap the space between two actions.
 * @property actionsSpacing the space between the picture and the row of actions below it.
 * @since 1.0.0
 */
@Immutable
public class GeneratedImageStyle(
    public val shape: Shape,
    public val border: Border,
    public val placeholderColor: Color,
    public val aspectRatio: Float,
    public val skeleton: SkeletonStyle,
    public val loadingIcon: IconGraphic,
    public val loadingIconSize: Dp,
    public val loadingColor: Color,
    public val loadingText: String,
    public val loadingTextStyle: TextStyle,
    public val loadingGap: Dp,
    public val actionsGap: Dp,
    public val actionsSpacing: Dp,
) {
    /**
     * Returns a copy of this [GeneratedImageStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        border: Border = this.border,
        placeholderColor: Color = this.placeholderColor,
        aspectRatio: Float = this.aspectRatio,
        skeleton: SkeletonStyle = this.skeleton,
        loadingIcon: IconGraphic = this.loadingIcon,
        loadingIconSize: Dp = this.loadingIconSize,
        loadingColor: Color = this.loadingColor,
        loadingText: String = this.loadingText,
        loadingTextStyle: TextStyle = this.loadingTextStyle,
        loadingGap: Dp = this.loadingGap,
        actionsGap: Dp = this.actionsGap,
        actionsSpacing: Dp = this.actionsSpacing,
    ): GeneratedImageStyle = GeneratedImageStyle(
        shape = shape,
        border = border,
        placeholderColor = placeholderColor,
        aspectRatio = aspectRatio,
        skeleton = skeleton,
        loadingIcon = loadingIcon,
        loadingIconSize = loadingIconSize,
        loadingColor = loadingColor,
        loadingText = loadingText,
        loadingTextStyle = loadingTextStyle,
        loadingGap = loadingGap,
        actionsGap = actionsGap,
        actionsSpacing = actionsSpacing,
    )

    override fun equals(other: Any?): Boolean = other is GeneratedImageStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "GeneratedImageStyle(" +
        "shape=$shape, " +
        "border=$border, " +
        "placeholderColor=$placeholderColor, " +
        "aspectRatio=$aspectRatio, " +
        "skeleton=$skeleton, " +
        "loadingIcon=$loadingIcon, " +
        "loadingIconSize=$loadingIconSize, " +
        "loadingColor=$loadingColor, " +
        "loadingText=$loadingText, " +
        "loadingTextStyle=$loadingTextStyle, " +
        "loadingGap=$loadingGap, " +
        "actionsGap=$actionsGap, " +
        "actionsSpacing=$actionsSpacing)"

    private fun values(): List<Any?> = listOf(
        shape,
        border,
        placeholderColor,
        aspectRatio,
        skeleton,
        loadingIcon,
        loadingIconSize,
        loadingColor,
        loadingText,
        loadingTextStyle,
        loadingGap,
        actionsGap,
        actionsSpacing,
    )
}
