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

private const val BYTE: Int = 255
private const val TURN: Int = 360
private const val WHOLE: Int = 100

/**
 * One part of a color that a [ColorPicker] takes as a number.
 *
 * @property highest the highest number the part takes; the lowest is zero.
 * @since 1.0.0
 */
public enum class ColorChannel(public val highest: Int) {
    /**
     * The red part, from 0 to 255.
     *
     * @since 1.0.0
     */
    Red(BYTE),

    /**
     * The green part, from 0 to 255.
     *
     * @since 1.0.0
     */
    Green(BYTE),

    /**
     * The blue part, from 0 to 255.
     *
     * @since 1.0.0
     */
    Blue(BYTE),

    /**
     * The hue in degrees, from 0 to 360.
     *
     * @since 1.0.0
     */
    Hue(TURN),

    /**
     * The saturation of HSL as a percentage.
     *
     * @since 1.0.0
     */
    Saturation(WHOLE),

    /**
     * The lightness of HSL as a percentage.
     *
     * @since 1.0.0
     */
    Lightness(WHOLE),
}
