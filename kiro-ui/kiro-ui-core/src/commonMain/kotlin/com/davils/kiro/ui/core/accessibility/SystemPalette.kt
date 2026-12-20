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

package com.davils.kiro.ui.core.accessibility

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colors a person chose in the system for everything on the screen, such as a contrast theme of Windows or the
 * forced colors of a browser.
 *
 * @property background the color behind texts.
 * @property foreground the color of texts.
 * @property control the color of buttons and other controls.
 * @property controlForeground the color of texts on [control].
 * @property highlight the color of what is selected.
 * @property highlightForeground the color of texts on [highlight].
 * @property disabledForeground the color of texts that cannot be used.
 * @since 1.0.0
 */
@Immutable
public class SystemPalette(
    public val background: Color,
    public val foreground: Color,
    public val control: Color,
    public val controlForeground: Color,
    public val highlight: Color,
    public val highlightForeground: Color,
    public val disabledForeground: Color,
) {
    /**
     * Returns a copy of this [SystemPalette] with the given values replaced and every other value kept.
     *
     * @param background the new value of [background].
     * @param foreground the new value of [foreground].
     * @param control the new value of [control].
     * @param controlForeground the new value of [controlForeground].
     * @param highlight the new value of [highlight].
     * @param highlightForeground the new value of [highlightForeground].
     * @param disabledForeground the new value of [disabledForeground].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        background: Color = this.background,
        foreground: Color = this.foreground,
        control: Color = this.control,
        controlForeground: Color = this.controlForeground,
        highlight: Color = this.highlight,
        highlightForeground: Color = this.highlightForeground,
        disabledForeground: Color = this.disabledForeground,
    ): SystemPalette = SystemPalette(
        background = background,
        foreground = foreground,
        control = control,
        controlForeground = controlForeground,
        highlight = highlight,
        highlightForeground = highlightForeground,
        disabledForeground = disabledForeground,
    )

    override fun equals(other: Any?): Boolean = other is SystemPalette && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SystemPalette(" +
        "background=$background, " +
        "foreground=$foreground, " +
        "control=$control, " +
        "controlForeground=$controlForeground, " +
        "highlight=$highlight, " +
        "highlightForeground=$highlightForeground, " +
        "disabledForeground=$disabledForeground)"

    private fun values(): List<Any?> = listOf(
        background,
        foreground,
        control,
        controlForeground,
        highlight,
        highlightForeground,
        disabledForeground,
    )
}
