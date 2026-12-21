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

package com.davils.kiro.ui.code.terminal

private const val RESET: Int = 0
private const val BOLD: Int = 1
private const val DIM: Int = 2
private const val ITALIC: Int = 3
private const val UNDERLINE: Int = 4
private const val NORMAL: Int = 22
private const val NOT_ITALIC: Int = 23
private const val NOT_UNDERLINED: Int = 24
private const val DEFAULT_FOREGROUND: Int = 39
private const val DEFAULT_BACKGROUND: Int = 49
private const val BRIGHT: Int = 8
private val foregrounds: IntRange = 30..37
private val backgrounds: IntRange = 40..47
private val brightForegrounds: IntRange = 90..97
private val brightBackgrounds: IntRange = 100..107

internal class AnsiFormat(
    val foreground: Int? = null,
    val background: Int? = null,
    val isBold: Boolean = false,
    val isDim: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderlined: Boolean = false,
) {
    fun with(code: Int): AnsiFormat = changes[code]?.invoke(this) ?: colored(code) ?: this

    fun withForeground(index: Int): AnsiFormat = copy(foreground = index)

    fun withBackground(index: Int): AnsiFormat = copy(background = index)

    private fun colored(code: Int): AnsiFormat? {
        val foreground = indexOf(code = code, range = foregrounds, offset = 0)
            ?: indexOf(code = code, range = brightForegrounds, offset = BRIGHT)
        if (foreground != null) return copy(foreground = foreground)
        val background = indexOf(code = code, range = backgrounds, offset = 0)
            ?: indexOf(code = code, range = brightBackgrounds, offset = BRIGHT)
        return background?.let { index -> copy(background = index) }
    }

    private fun copy(
        foreground: Int? = this.foreground,
        background: Int? = this.background,
        isBold: Boolean = this.isBold,
        isDim: Boolean = this.isDim,
        isItalic: Boolean = this.isItalic,
        isUnderlined: Boolean = this.isUnderlined,
    ): AnsiFormat = AnsiFormat(
        foreground = foreground,
        background = background,
        isBold = isBold,
        isDim = isDim,
        isItalic = isItalic,
        isUnderlined = isUnderlined,
    )

    private companion object {
        val changes: Map<Int, (AnsiFormat) -> AnsiFormat> = mapOf(
            RESET to { _ -> AnsiFormat() },
            BOLD to { format -> format.copy(isBold = true) },
            DIM to { format -> format.copy(isDim = true) },
            ITALIC to { format -> format.copy(isItalic = true) },
            UNDERLINE to { format -> format.copy(isUnderlined = true) },
            NORMAL to { format -> format.copy(isBold = false, isDim = false) },
            NOT_ITALIC to { format -> format.copy(isItalic = false) },
            NOT_UNDERLINED to { format -> format.copy(isUnderlined = false) },
            DEFAULT_FOREGROUND to { format -> format.copy(foreground = null) },
            DEFAULT_BACKGROUND to { format -> format.copy(background = null) },
        )

        fun indexOf(code: Int, range: IntRange, offset: Int): Int? =
            (code - range.first + offset).takeIf { code in range }
    }
}
