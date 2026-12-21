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

package com.davils.kiro.ui.effects.testimonials

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look, the motion and the texts of [AnimatedTestimonials].
 *
 * @property gap the space between the pictures and the texts.
 * @property textGap the space between the name, the role, the quote and the buttons.
 * @property pictureSize the size of the pictures.
 * @property pictureShape the shape of a picture.
 * @property pictureColor the color behind a picture and of a picture without an image.
 * @property pictureContentColor the color of the initials on a picture without an image.
 * @property pictureTextStyle the text style of the initials on a picture without an image.
 * @property pictureTilt the largest angle in degrees a picture behind the current one is turned by.
 * @property backScale the scale of a picture behind the current one.
 * @property shuffle the animation of the pictures when the current one changes.
 * @property nameStyle the text style of the name.
 * @property nameColor the color of the name.
 * @property roleStyle the text style of the role.
 * @property roleColor the color of the role.
 * @property quoteStyle the text style of the quote.
 * @property quoteColor the color of the quote.
 * @property wordStep the time between two words of the quote that appear.
 * @property interval the time a testimonial stays before the next one comes by itself.
 * @property button the style of the previous and the next button.
 * @property previousIcon the icon of the previous button.
 * @property nextIcon the icon of the next button.
 * @property label the name of the region of the testimonials, for a screen reader.
 * @property previousLabel the label of the previous button.
 * @property nextLabel the label of the next button.
 * @property position what a screen reader hears when a person changes the testimonial, from its place, counted from
 * one, and the number of testimonials.
 * @since 1.0.0
 */
@Immutable
public class AnimatedTestimonialsStyle(
    public val gap: Dp,
    public val textGap: Dp,
    public val pictureSize: Dp,
    public val pictureShape: Shape,
    public val pictureColor: Color,
    public val pictureContentColor: Color,
    public val pictureTextStyle: TextStyle,
    public val pictureTilt: Float,
    public val backScale: Float,
    public val shuffle: AnimationSpec<Float>,
    public val nameStyle: TextStyle,
    public val nameColor: Color,
    public val roleStyle: TextStyle,
    public val roleColor: Color,
    public val quoteStyle: TextStyle,
    public val quoteColor: Color,
    public val wordStep: Duration,
    public val interval: Duration,
    public val button: ButtonStyle,
    public val previousIcon: IconGraphic,
    public val nextIcon: IconGraphic,
    public val label: String,
    public val previousLabel: String,
    public val nextLabel: String,
    public val position: (current: Int, total: Int) -> String,
) {
    /**
     * Returns a copy of this [AnimatedTestimonialsStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        gap: Dp = this.gap,
        textGap: Dp = this.textGap,
        pictureSize: Dp = this.pictureSize,
        pictureShape: Shape = this.pictureShape,
        pictureColor: Color = this.pictureColor,
        pictureContentColor: Color = this.pictureContentColor,
        pictureTextStyle: TextStyle = this.pictureTextStyle,
        pictureTilt: Float = this.pictureTilt,
        backScale: Float = this.backScale,
        shuffle: AnimationSpec<Float> = this.shuffle,
        nameStyle: TextStyle = this.nameStyle,
        nameColor: Color = this.nameColor,
        roleStyle: TextStyle = this.roleStyle,
        roleColor: Color = this.roleColor,
        quoteStyle: TextStyle = this.quoteStyle,
        quoteColor: Color = this.quoteColor,
        wordStep: Duration = this.wordStep,
        interval: Duration = this.interval,
        button: ButtonStyle = this.button,
        previousIcon: IconGraphic = this.previousIcon,
        nextIcon: IconGraphic = this.nextIcon,
        label: String = this.label,
        previousLabel: String = this.previousLabel,
        nextLabel: String = this.nextLabel,
        position: (current: Int, total: Int) -> String = this.position,
    ): AnimatedTestimonialsStyle = AnimatedTestimonialsStyle(
        gap = gap,
        textGap = textGap,
        pictureSize = pictureSize,
        pictureShape = pictureShape,
        pictureColor = pictureColor,
        pictureContentColor = pictureContentColor,
        pictureTextStyle = pictureTextStyle,
        pictureTilt = pictureTilt,
        backScale = backScale,
        shuffle = shuffle,
        nameStyle = nameStyle,
        nameColor = nameColor,
        roleStyle = roleStyle,
        roleColor = roleColor,
        quoteStyle = quoteStyle,
        quoteColor = quoteColor,
        wordStep = wordStep,
        interval = interval,
        button = button,
        previousIcon = previousIcon,
        nextIcon = nextIcon,
        label = label,
        previousLabel = previousLabel,
        nextLabel = nextLabel,
        position = position,
    )

    override fun equals(other: Any?): Boolean = other is AnimatedTestimonialsStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AnimatedTestimonialsStyle(" +
        "gap=$gap, " +
        "textGap=$textGap, " +
        "pictureSize=$pictureSize, " +
        "pictureShape=$pictureShape, " +
        "pictureColor=$pictureColor, " +
        "pictureContentColor=$pictureContentColor, " +
        "pictureTextStyle=$pictureTextStyle, " +
        "pictureTilt=$pictureTilt, " +
        "backScale=$backScale, " +
        "shuffle=$shuffle, " +
        "nameStyle=$nameStyle, " +
        "nameColor=$nameColor, " +
        "roleStyle=$roleStyle, " +
        "roleColor=$roleColor, " +
        "quoteStyle=$quoteStyle, " +
        "quoteColor=$quoteColor, " +
        "wordStep=$wordStep, " +
        "interval=$interval, " +
        "button=$button, " +
        "previousIcon=$previousIcon, " +
        "nextIcon=$nextIcon, " +
        "label=$label, " +
        "previousLabel=$previousLabel, " +
        "nextLabel=$nextLabel, " +
        "position=$position)"

    private fun values(): List<Any?> = listOf(
        gap,
        textGap,
        pictureSize,
        pictureShape,
        pictureColor,
        pictureContentColor,
        pictureTextStyle,
        pictureTilt,
        backScale,
        shuffle,
        nameStyle,
        nameColor,
        roleStyle,
        roleColor,
        quoteStyle,
        quoteColor,
        wordStep,
        interval,
        button,
        previousIcon,
        nextIcon,
        label,
        previousLabel,
        nextLabel,
        position,
    )
}
