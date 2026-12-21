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

package com.davils.kiro.ui.components.creditcard

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look, the texts and the motion of a [CreditCard].
 *
 * @property width the width of the card, which grows with the text.
 * @property aspectRatio the width of the card divided by its height.
 * @property shape the shape of the card.
 * @property container the color of the card.
 * @property border the border of the card.
 * @property padding the space between the edge of the card and its content.
 * @property contentColor the color of the number, the holder and the expiry.
 * @property numberStyle the text style of the number.
 * @property valueStyle the text style of the holder and the expiry.
 * @property labelStyle the text style of the captions.
 * @property labelColor the color of the captions.
 * @property labelGap the space between a caption and its value.
 * @property chipWidth the width of the chip, which grows with the text.
 * @property chipHeight the height of the chip, which grows with the text.
 * @property chipShape the shape of the chip.
 * @property chipColor the color of the chip.
 * @property chipBorder the border of the chip.
 * @property stripeColor the color of the stripe on the back.
 * @property stripeHeight the height of the stripe, which grows with the text.
 * @property stripeOffset the distance of the stripe from the top of the card.
 * @property signatureColor the color of the signature area on the back.
 * @property signatureHeight the minimum height of the signature area, which grows with the text.
 * @property signatureShape the shape of the signature area.
 * @property codeStyle the text style of the security code.
 * @property codeColor the color of the security code.
 * @property label the spoken name of the card.
 * @property frontLabel the spoken state while the front shows.
 * @property backLabel the spoken state while the back shows.
 * @property holderLabel the caption of the holder.
 * @property expiryLabel the caption of the expiry.
 * @property securityCodeLabel the caption of the security code.
 * @property flip the animation of the turn from one side to the other.
 * @property fade the animation of the cross-fade that replaces the turn when the motion is reduced.
 * @property isFlipAnimated whether the card turns; `false` fades from one side to the other.
 * @property perspective the distance of the camera from the turning card, which the density scales; a larger distance
 * flattens the turn.
 * @since 1.0.0
 */
@Immutable
public class CreditCardStyle(
    public val width: Dp,
    public val aspectRatio: Float,
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val contentColor: Color,
    public val numberStyle: TextStyle,
    public val valueStyle: TextStyle,
    public val labelStyle: TextStyle,
    public val labelColor: Color,
    public val labelGap: Dp,
    public val chipWidth: Dp,
    public val chipHeight: Dp,
    public val chipShape: Shape,
    public val chipColor: Color,
    public val chipBorder: Border,
    public val stripeColor: Color,
    public val stripeHeight: Dp,
    public val stripeOffset: Dp,
    public val signatureColor: Color,
    public val signatureHeight: Dp,
    public val signatureShape: Shape,
    public val codeStyle: TextStyle,
    public val codeColor: Color,
    public val label: String,
    public val frontLabel: String,
    public val backLabel: String,
    public val holderLabel: String,
    public val expiryLabel: String,
    public val securityCodeLabel: String,
    public val flip: AnimationSpec<Float>,
    public val fade: AnimationSpec<Float>,
    public val isFlipAnimated: Boolean,
    public val perspective: Float,
) {
    /**
     * Returns a copy of this [CreditCardStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        width: Dp = this.width,
        aspectRatio: Float = this.aspectRatio,
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        contentColor: Color = this.contentColor,
        numberStyle: TextStyle = this.numberStyle,
        valueStyle: TextStyle = this.valueStyle,
        labelStyle: TextStyle = this.labelStyle,
        labelColor: Color = this.labelColor,
        labelGap: Dp = this.labelGap,
        chipWidth: Dp = this.chipWidth,
        chipHeight: Dp = this.chipHeight,
        chipShape: Shape = this.chipShape,
        chipColor: Color = this.chipColor,
        chipBorder: Border = this.chipBorder,
        stripeColor: Color = this.stripeColor,
        stripeHeight: Dp = this.stripeHeight,
        stripeOffset: Dp = this.stripeOffset,
        signatureColor: Color = this.signatureColor,
        signatureHeight: Dp = this.signatureHeight,
        signatureShape: Shape = this.signatureShape,
        codeStyle: TextStyle = this.codeStyle,
        codeColor: Color = this.codeColor,
        label: String = this.label,
        frontLabel: String = this.frontLabel,
        backLabel: String = this.backLabel,
        holderLabel: String = this.holderLabel,
        expiryLabel: String = this.expiryLabel,
        securityCodeLabel: String = this.securityCodeLabel,
        flip: AnimationSpec<Float> = this.flip,
        fade: AnimationSpec<Float> = this.fade,
        isFlipAnimated: Boolean = this.isFlipAnimated,
        perspective: Float = this.perspective,
    ): CreditCardStyle = CreditCardStyle(
        width = width,
        aspectRatio = aspectRatio,
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        contentColor = contentColor,
        numberStyle = numberStyle,
        valueStyle = valueStyle,
        labelStyle = labelStyle,
        labelColor = labelColor,
        labelGap = labelGap,
        chipWidth = chipWidth,
        chipHeight = chipHeight,
        chipShape = chipShape,
        chipColor = chipColor,
        chipBorder = chipBorder,
        stripeColor = stripeColor,
        stripeHeight = stripeHeight,
        stripeOffset = stripeOffset,
        signatureColor = signatureColor,
        signatureHeight = signatureHeight,
        signatureShape = signatureShape,
        codeStyle = codeStyle,
        codeColor = codeColor,
        label = label,
        frontLabel = frontLabel,
        backLabel = backLabel,
        holderLabel = holderLabel,
        expiryLabel = expiryLabel,
        securityCodeLabel = securityCodeLabel,
        flip = flip,
        fade = fade,
        isFlipAnimated = isFlipAnimated,
        perspective = perspective,
    )

    override fun equals(other: Any?): Boolean = other is CreditCardStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CreditCardStyle(" +
        "width=$width, " +
        "aspectRatio=$aspectRatio, " +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "contentColor=$contentColor, " +
        "numberStyle=$numberStyle, " +
        "valueStyle=$valueStyle, " +
        "labelStyle=$labelStyle, " +
        "labelColor=$labelColor, " +
        "labelGap=$labelGap, " +
        "chipWidth=$chipWidth, " +
        "chipHeight=$chipHeight, " +
        "chipShape=$chipShape, " +
        "chipColor=$chipColor, " +
        "chipBorder=$chipBorder, " +
        "stripeColor=$stripeColor, " +
        "stripeHeight=$stripeHeight, " +
        "stripeOffset=$stripeOffset, " +
        "signatureColor=$signatureColor, " +
        "signatureHeight=$signatureHeight, " +
        "signatureShape=$signatureShape, " +
        "codeStyle=$codeStyle, " +
        "codeColor=$codeColor, " +
        "label=$label, " +
        "frontLabel=$frontLabel, " +
        "backLabel=$backLabel, " +
        "holderLabel=$holderLabel, " +
        "expiryLabel=$expiryLabel, " +
        "securityCodeLabel=$securityCodeLabel, " +
        "flip=$flip, " +
        "fade=$fade, " +
        "isFlipAnimated=$isFlipAnimated, " +
        "perspective=$perspective)"

    private fun values(): List<Any?> = listOf(
        width,
        aspectRatio,
        shape,
        container,
        border,
        padding,
        contentColor,
        numberStyle,
        valueStyle,
        labelStyle,
        labelColor,
        labelGap,
        chipWidth,
        chipHeight,
        chipShape,
        chipColor,
        chipBorder,
        stripeColor,
        stripeHeight,
        stripeOffset,
        signatureColor,
        signatureHeight,
        signatureShape,
        codeStyle,
        codeColor,
        label,
        frontLabel,
        backLabel,
        holderLabel,
        expiryLabel,
        securityCodeLabel,
        flip,
        fade,
        isFlipAnimated,
        perspective,
    )
}
