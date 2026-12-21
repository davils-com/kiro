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

package com.davils.kiro.ui.media.signaturepad

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [SignaturePad].
 *
 * @property height the least height of the pad.
 * @property shape the shape of the pad.
 * @property container the color of the pad.
 * @property border the border of the pad.
 * @property padding the space between the edge of the pad and its line and texts.
 * @property gap the space between the pad and the row of its controls, and between two controls.
 * @property strokeColor the color of the strokes and of a typed name.
 * @property strokeWidth the width of a stroke.
 * @property pointSpacing the least distance between two points of a stroke; closer points are left out.
 * @property baselineColor the color of the line a signature stands on.
 * @property baselineWidth the width of the line a signature stands on.
 * @property baseline where the line lies, as a fraction of the height of the pad.
 * @property hintStyle the text style of the hint on an empty pad.
 * @property hintColor the color of the hint on an empty pad.
 * @property typedStyle the text style of a typed name on the pad.
 * @property undoIcon the icon of the button that removes the last stroke.
 * @property clearIcon the icon of the button that removes the whole signature.
 * @property disabledAlpha the alpha of a disabled pad.
 * @property label the spoken name of the pad.
 * @property emptyText the spoken state of an empty pad.
 * @property signedText the spoken state of a pad that holds a signature.
 * @property hint the hint on an empty pad.
 * @property undoLabel the spoken name of the button that removes the last stroke.
 * @property clearLabel the spoken name of the button that removes the whole signature.
 * @property typedLabel the label and the placeholder of the input that takes a typed name.
 * @since 1.0.0
 */
@Immutable
public class SignaturePadStyle(
    public val height: Dp,
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val strokeColor: Color,
    public val strokeWidth: Dp,
    public val pointSpacing: Dp,
    public val baselineColor: Color,
    public val baselineWidth: Dp,
    public val baseline: Float,
    public val hintStyle: TextStyle,
    public val hintColor: Color,
    public val typedStyle: TextStyle,
    public val undoIcon: IconGraphic,
    public val clearIcon: IconGraphic,
    public val disabledAlpha: Float,
    public val label: String,
    public val emptyText: String,
    public val signedText: String,
    public val hint: String,
    public val undoLabel: String,
    public val clearLabel: String,
    public val typedLabel: String,
) {
    /**
     * Returns a copy of this [SignaturePadStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        height: Dp = this.height,
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        strokeColor: Color = this.strokeColor,
        strokeWidth: Dp = this.strokeWidth,
        pointSpacing: Dp = this.pointSpacing,
        baselineColor: Color = this.baselineColor,
        baselineWidth: Dp = this.baselineWidth,
        baseline: Float = this.baseline,
        hintStyle: TextStyle = this.hintStyle,
        hintColor: Color = this.hintColor,
        typedStyle: TextStyle = this.typedStyle,
        undoIcon: IconGraphic = this.undoIcon,
        clearIcon: IconGraphic = this.clearIcon,
        disabledAlpha: Float = this.disabledAlpha,
        label: String = this.label,
        emptyText: String = this.emptyText,
        signedText: String = this.signedText,
        hint: String = this.hint,
        undoLabel: String = this.undoLabel,
        clearLabel: String = this.clearLabel,
        typedLabel: String = this.typedLabel,
    ): SignaturePadStyle = SignaturePadStyle(
        height = height,
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        strokeColor = strokeColor,
        strokeWidth = strokeWidth,
        pointSpacing = pointSpacing,
        baselineColor = baselineColor,
        baselineWidth = baselineWidth,
        baseline = baseline,
        hintStyle = hintStyle,
        hintColor = hintColor,
        typedStyle = typedStyle,
        undoIcon = undoIcon,
        clearIcon = clearIcon,
        disabledAlpha = disabledAlpha,
        label = label,
        emptyText = emptyText,
        signedText = signedText,
        hint = hint,
        undoLabel = undoLabel,
        clearLabel = clearLabel,
        typedLabel = typedLabel,
    )

    override fun equals(other: Any?): Boolean = other is SignaturePadStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SignaturePadStyle(" +
        "height=$height, " +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "strokeColor=$strokeColor, " +
        "strokeWidth=$strokeWidth, " +
        "pointSpacing=$pointSpacing, " +
        "baselineColor=$baselineColor, " +
        "baselineWidth=$baselineWidth, " +
        "baseline=$baseline, " +
        "hintStyle=$hintStyle, " +
        "hintColor=$hintColor, " +
        "typedStyle=$typedStyle, " +
        "undoIcon=$undoIcon, " +
        "clearIcon=$clearIcon, " +
        "disabledAlpha=$disabledAlpha, " +
        "label=$label, " +
        "emptyText=$emptyText, " +
        "signedText=$signedText, " +
        "hint=$hint, " +
        "undoLabel=$undoLabel, " +
        "clearLabel=$clearLabel, " +
        "typedLabel=$typedLabel)"

    private fun values(): List<Any?> = listOf(
        height,
        shape,
        container,
        border,
        padding,
        gap,
        strokeColor,
        strokeWidth,
        pointSpacing,
        baselineColor,
        baselineWidth,
        baseline,
        hintStyle,
        hintColor,
        typedStyle,
        undoIcon,
        clearIcon,
        disabledAlpha,
        label,
        emptyText,
        signedText,
        hint,
        undoLabel,
        clearLabel,
        typedLabel,
    )
}
