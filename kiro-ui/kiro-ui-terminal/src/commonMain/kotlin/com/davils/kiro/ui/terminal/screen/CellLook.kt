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

package com.davils.kiro.ui.terminal.screen

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The look of the cells of a [ScreenRun].
 *
 * @property foreground the color of the text, or [Color.Unspecified] for that of the terminal.
 * @property background the color behind the text, or [Color.Unspecified] for that of the terminal.
 * @property isBold whether the text is bold.
 * @property isItalic whether the text is italic.
 * @property isBlinking whether the text comes and goes. It stays while the motion is reduced.
 * @property isStruck whether a line goes through the text.
 * @property isOverlined whether a line goes over the text.
 * @property underline the line under the text, or `null` for none.
 * @property underlineColor the color of [underline], or [Color.Unspecified] for that of the text.
 * @since 1.0.0
 */
@Immutable
public class CellLook(
    public val foreground: Color = Color.Unspecified,
    public val background: Color = Color.Unspecified,
    public val isBold: Boolean = false,
    public val isItalic: Boolean = false,
    public val isBlinking: Boolean = false,
    public val isStruck: Boolean = false,
    public val isOverlined: Boolean = false,
    public val underline: UnderlineLook? = null,
    public val underlineColor: Color = Color.Unspecified,
) {
    internal val isPlain: Boolean = !isStruck && !isOverlined && underline == null

    override fun equals(other: Any?): Boolean = this === other || (other is CellLook && values() == other.values())

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CellLook(" +
        "foreground=$foreground, " +
        "background=$background, " +
        "isBold=$isBold, " +
        "isItalic=$isItalic, " +
        "isBlinking=$isBlinking, " +
        "isStruck=$isStruck, " +
        "isOverlined=$isOverlined, " +
        "underline=${underline ?: "null"}, " +
        "underlineColor=$underlineColor)"

    private fun values(): List<Any?> = listOf(
        foreground,
        background,
        isBold,
        isItalic,
        isBlinking,
        isStruck,
        isOverlined,
        underline,
        underlineColor,
    )

    /**
     * Holds the usual look.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Text in the colors of the terminal without any mark.
         *
         * @since 1.0.0
         */
        public val Default: CellLook = CellLook()
    }
}
