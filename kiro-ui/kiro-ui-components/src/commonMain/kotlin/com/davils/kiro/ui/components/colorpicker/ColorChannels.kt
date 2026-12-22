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

/**
 * The numbers a [ColorPicker] shows a color as, one field for each.
 *
 * @property channels the parts of the color, in the order of their fields.
 * @since 1.0.0
 */
public enum class ColorChannels(public val channels: List<ColorChannel>) {
    /**
     * Red, green and blue.
     *
     * @since 1.0.0
     */
    Rgb(listOf(ColorChannel.Red, ColorChannel.Green, ColorChannel.Blue)),

    /**
     * Hue, saturation and lightness.
     *
     * @since 1.0.0
     */
    Hsl(listOf(ColorChannel.Hue, ColorChannel.Saturation, ColorChannel.Lightness)),
}
