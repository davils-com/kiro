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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.TerminalColors
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val RED: Int = 31
private const val GREEN_BEHIND: Int = 42

class TerminalTextTest : FunSpec({
    val theme = Theme.light()
    val style = TerminalStyles.Default.resolve(theme)

    test("colors text from the palette of the style") {
        val red = AnsiFormat().with(RED)
        val span = spanStyleOf(format = red.with(GREEN_BEHIND), style = style)

        span.color shouldBe theme.colors.status.critical.content
        span.background shouldBe theme.colors.status.success.soft
    }

    test("gives dim text the dim color and leaves plain text to the line") {
        spanStyleOf(format = AnsiFormat().with(2), style = style).color shouldBe style.dimColor
        spanStyleOf(format = AnsiFormat(), style = style).color shouldBe Color.Unspecified
    }

    test("shows bold, italic and underlined text") {
        val span = spanStyleOf(format = AnsiFormat(isBold = true, isItalic = true, isUnderlined = true), style = style)

        span.fontWeight shouldBe FontWeight.Bold
        span.fontStyle shouldBe FontStyle.Italic
        span.textDecoration shouldBe TextDecoration.Underline
        annotatedOf(spans = ansiSpansOf("\u001B[1mok"), style = style).text shouldBe "ok"
    }

    test("has sixteen colors in front of text and behind it") {
        val palette = style.palette

        palette.colors.size shouldBe palette.backgrounds.size
        palette.colors.first() shouldBe theme.colors.content.strong
        palette.colors.last() shouldBe theme.colors.content.strong
        shouldThrow<IllegalArgumentException> { AnsiPalette(colors = emptyList(), backgrounds = palette.backgrounds) }
        shouldThrow<IllegalArgumentException> { AnsiPalette(colors = palette.colors, backgrounds = emptyList()) }
    }

    test("takes the sixteen colors a theme names") {
        val named = TerminalColors.of(theme.colors)
        val colored = theme.copy(colors = theme.colors.copy(terminal = named))

        TerminalStyles.Default.resolve(colored).palette shouldBe
            AnsiPalette(colors = named.ansi, backgrounds = named.ansi)
    }
})
