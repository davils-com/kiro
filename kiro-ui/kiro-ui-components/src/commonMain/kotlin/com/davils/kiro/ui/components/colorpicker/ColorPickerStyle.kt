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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.input.InputStyle
import com.davils.kiro.ui.core.style.Border

/**
 * The look, the texts and the keys of a [ColorPicker].
 *
 * @property width the width of the picker; a width on its modifier wins.
 * @property gap the space between the parts of the picker.
 * @property areaHeight the height of the area that sets the saturation and the brightness.
 * @property areaShape the shape of the area.
 * @property areaBorder the border of the area.
 * @property thumbSize the diameter of the thumb of the area.
 * @property thumbBorder the border of every thumb, around the color it marks.
 * @property thumbOutline the line around the border of every thumb, which keeps it visible on a light color.
 * @property trackHeight the height of the hue slider and of the opacity slider, which is the height that takes the
 * pointer.
 * @property trackThickness the thickness of the band of a slider.
 * @property trackThumbSize the diameter of the thumb of a slider.
 * @property ring the ring around the area or a slider while the keyboard is on it.
 * @property checkerSize the size of a square of the checker pattern behind a translucent color.
 * @property checkerLight the lighter color of the checker pattern.
 * @property checkerDark the darker color of the checker pattern.
 * @property input the look of the field for the hexadecimal digits.
 * @property channels the numbers the picker shows the color as, one field for each, or `null` for none.
 * @property channelLabelStyle the text style of the label above the field of a part of the color.
 * @property channelLabelColor the color of that label.
 * @property channelGap the space between that label and its field.
 * @property previewSize the size of the square beside the field that shows the color.
 * @property swatchSize the size of a swatch.
 * @property swatchGap the space between two swatches.
 * @property swatchShape the shape of a swatch and of the square that shows the color.
 * @property swatchBorder the border of a swatch and of the square that shows the color.
 * @property selectedBorder the border of the swatch whose color is chosen.
 * @property areaLabel the spoken name of the area.
 * @property hueLabel the spoken name of the hue slider.
 * @property alphaLabel the spoken name of the opacity slider.
 * @property hexLabel the spoken name of the field for the hexadecimal digits.
 * @property channelLabel the name of the field of a part of the color.
 * @property areaValue the spoken value of the area for a saturation and a brightness from `0` to `1`.
 * @property hueValue the spoken value of the hue slider for a hue in degrees.
 * @property alphaValue the spoken value of the opacity slider for an opacity from `0` to `1`.
 * @property swatchLabel the spoken name of a swatch for its color in hexadecimal digits.
 * @property largeSteps how many steps Page Up, Page Down and an arrow key with Shift move a thumb by.
 * @property disabledAlpha the opacity of a picker that cannot be changed.
 * @since 1.0.0
 */
@Immutable
public class ColorPickerStyle(
    public val width: Dp,
    public val gap: Dp,
    public val areaHeight: Dp,
    public val areaShape: Shape,
    public val areaBorder: Border,
    public val thumbSize: Dp,
    public val thumbBorder: Border,
    public val thumbOutline: Border,
    public val trackHeight: Dp,
    public val trackThickness: Dp,
    public val trackThumbSize: Dp,
    public val ring: Border,
    public val checkerSize: Dp,
    public val checkerLight: Color,
    public val checkerDark: Color,
    public val input: InputStyle,
    public val channels: ColorChannels?,
    public val channelLabelStyle: TextStyle,
    public val channelLabelColor: Color,
    public val channelGap: Dp,
    public val previewSize: Dp,
    public val swatchSize: Dp,
    public val swatchGap: Dp,
    public val swatchShape: Shape,
    public val swatchBorder: Border,
    public val selectedBorder: Border,
    public val areaLabel: String,
    public val hueLabel: String,
    public val alphaLabel: String,
    public val hexLabel: String,
    public val channelLabel: (channel: ColorChannel) -> String,
    public val areaValue: (saturation: Float, brightness: Float) -> String,
    public val hueValue: (hue: Float) -> String,
    public val alphaValue: (alpha: Float) -> String,
    public val swatchLabel: (hex: String) -> String,
    public val largeSteps: Int,
    public val disabledAlpha: Float,
) {
    /**
     * Returns a copy of this [ColorPickerStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        width: Dp = this.width,
        gap: Dp = this.gap,
        areaHeight: Dp = this.areaHeight,
        areaShape: Shape = this.areaShape,
        areaBorder: Border = this.areaBorder,
        thumbSize: Dp = this.thumbSize,
        thumbBorder: Border = this.thumbBorder,
        thumbOutline: Border = this.thumbOutline,
        trackHeight: Dp = this.trackHeight,
        trackThickness: Dp = this.trackThickness,
        trackThumbSize: Dp = this.trackThumbSize,
        ring: Border = this.ring,
        checkerSize: Dp = this.checkerSize,
        checkerLight: Color = this.checkerLight,
        checkerDark: Color = this.checkerDark,
        input: InputStyle = this.input,
        channels: ColorChannels? = this.channels,
        channelLabelStyle: TextStyle = this.channelLabelStyle,
        channelLabelColor: Color = this.channelLabelColor,
        channelGap: Dp = this.channelGap,
        previewSize: Dp = this.previewSize,
        swatchSize: Dp = this.swatchSize,
        swatchGap: Dp = this.swatchGap,
        swatchShape: Shape = this.swatchShape,
        swatchBorder: Border = this.swatchBorder,
        selectedBorder: Border = this.selectedBorder,
        areaLabel: String = this.areaLabel,
        hueLabel: String = this.hueLabel,
        alphaLabel: String = this.alphaLabel,
        hexLabel: String = this.hexLabel,
        channelLabel: (channel: ColorChannel) -> String = this.channelLabel,
        areaValue: (saturation: Float, brightness: Float) -> String = this.areaValue,
        hueValue: (hue: Float) -> String = this.hueValue,
        alphaValue: (alpha: Float) -> String = this.alphaValue,
        swatchLabel: (hex: String) -> String = this.swatchLabel,
        largeSteps: Int = this.largeSteps,
        disabledAlpha: Float = this.disabledAlpha,
    ): ColorPickerStyle = ColorPickerStyle(
        width = width,
        gap = gap,
        areaHeight = areaHeight,
        areaShape = areaShape,
        areaBorder = areaBorder,
        thumbSize = thumbSize,
        thumbBorder = thumbBorder,
        thumbOutline = thumbOutline,
        trackHeight = trackHeight,
        trackThickness = trackThickness,
        trackThumbSize = trackThumbSize,
        ring = ring,
        checkerSize = checkerSize,
        checkerLight = checkerLight,
        checkerDark = checkerDark,
        input = input,
        channels = channels,
        channelLabelStyle = channelLabelStyle,
        channelLabelColor = channelLabelColor,
        channelGap = channelGap,
        previewSize = previewSize,
        swatchSize = swatchSize,
        swatchGap = swatchGap,
        swatchShape = swatchShape,
        swatchBorder = swatchBorder,
        selectedBorder = selectedBorder,
        areaLabel = areaLabel,
        hueLabel = hueLabel,
        alphaLabel = alphaLabel,
        hexLabel = hexLabel,
        channelLabel = channelLabel,
        areaValue = areaValue,
        hueValue = hueValue,
        alphaValue = alphaValue,
        swatchLabel = swatchLabel,
        largeSteps = largeSteps,
        disabledAlpha = disabledAlpha,
    )

    override fun equals(other: Any?): Boolean = other is ColorPickerStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ColorPickerStyle(" +
        "width=$width, " +
        "gap=$gap, " +
        "areaHeight=$areaHeight, " +
        "areaShape=$areaShape, " +
        "areaBorder=$areaBorder, " +
        "thumbSize=$thumbSize, " +
        "thumbBorder=$thumbBorder, " +
        "thumbOutline=$thumbOutline, " +
        "trackHeight=$trackHeight, " +
        "trackThickness=$trackThickness, " +
        "trackThumbSize=$trackThumbSize, " +
        "ring=$ring, " +
        "checkerSize=$checkerSize, " +
        "checkerLight=$checkerLight, " +
        "checkerDark=$checkerDark, " +
        "input=$input, " +
        "channels=${channels?.name.orEmpty()}, " +
        "channelLabelStyle=$channelLabelStyle, " +
        "channelLabelColor=$channelLabelColor, " +
        "channelGap=$channelGap, " +
        "previewSize=$previewSize, " +
        "swatchSize=$swatchSize, " +
        "swatchGap=$swatchGap, " +
        "swatchShape=$swatchShape, " +
        "swatchBorder=$swatchBorder, " +
        "selectedBorder=$selectedBorder, " +
        "areaLabel=$areaLabel, " +
        "hueLabel=$hueLabel, " +
        "alphaLabel=$alphaLabel, " +
        "hexLabel=$hexLabel, " +
        "channelLabel=$channelLabel, " +
        "areaValue=$areaValue, " +
        "hueValue=$hueValue, " +
        "alphaValue=$alphaValue, " +
        "swatchLabel=$swatchLabel, " +
        "largeSteps=$largeSteps, " +
        "disabledAlpha=$disabledAlpha)"

    private fun values(): List<Any?> = listOf(
        width,
        gap,
        areaHeight,
        areaShape,
        areaBorder,
        thumbSize,
        thumbBorder,
        thumbOutline,
        trackHeight,
        trackThickness,
        trackThumbSize,
        ring,
        checkerSize,
        checkerLight,
        checkerDark,
        input,
        channels,
        channelLabelStyle,
        channelLabelColor,
        channelGap,
        previewSize,
        swatchSize,
        swatchGap,
        swatchShape,
        swatchBorder,
        selectedBorder,
        areaLabel,
        hueLabel,
        alphaLabel,
        hexLabel,
        channelLabel,
        areaValue,
        hueValue,
        alphaValue,
        swatchLabel,
        largeSteps,
        disabledAlpha,
    )
}
