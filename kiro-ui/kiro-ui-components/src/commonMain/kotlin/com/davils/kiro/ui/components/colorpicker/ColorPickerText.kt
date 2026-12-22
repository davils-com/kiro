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

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.texts.ComponentTexts
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private const val PERCENT: Float = 100f

private val names: Map<ColorChannel, Message> = mapOf(
    ColorChannel.Red to ComponentTexts.colorPicker.red,
    ColorChannel.Green to ComponentTexts.colorPicker.green,
    ColorChannel.Blue to ComponentTexts.colorPicker.blue,
    ColorChannel.Hue to ComponentTexts.colorPicker.hue,
    ColorChannel.Saturation to ComponentTexts.colorPicker.saturation,
    ColorChannel.Lightness to ComponentTexts.colorPicker.lightness,
)

internal class ColorPickerText(private val formats: Formats) {
    fun area(saturation: Float, brightness: Float): String {
        val message = ComponentTexts.colorPicker.areaValue(
            saturation = percent(saturation),
            brightness = percent(brightness),
        )
        return message.text(formats)
    }

    fun hue(hue: Float): String {
        val message = ComponentTexts.angleSlider.value(value = Decimal.of(hue.roundToLong()))
        return message.text(formats)
    }

    fun alpha(alpha: Float): String = percent(alpha)

    fun swatch(hex: String): String {
        val message = ComponentTexts.colorPicker.swatch(hex = hex)
        return message.text(formats)
    }

    fun channel(channel: ColorChannel): String = names.getValue(channel).text(formats)

    override fun equals(other: Any?): Boolean = other is ColorPickerText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()

    private fun percent(fraction: Float): String {
        val ratio = Decimal.of(value = (fraction * PERCENT).roundToInt() / PERCENT.toDouble())
        return formats.percent(ratio)
    }
}
