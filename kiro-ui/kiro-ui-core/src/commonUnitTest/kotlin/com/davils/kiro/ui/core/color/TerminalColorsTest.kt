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

package com.davils.kiro.ui.core.color

import androidx.compose.ui.graphics.Color
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

private const val ANSI_COLORS: Int = 16

private const val BRIGHT_RED: Int = 9

class TerminalColorsTest : FunSpec({
    context("the names of the colors") {
        test("lead to them") {
            TerminalColor.entries.map { color -> TerminalColor.of(color.key) } shouldContainExactly
                TerminalColor.entries
            TerminalColor.of("purple").shouldBeNull()
        }

        test("count the ANSI colors from black to bright white") {
            TerminalColor.ansi shouldHaveSize ANSI_COLORS
            TerminalColor.ansi.first() shouldBe TerminalColor.Black
            TerminalColor.ansi[BRIGHT_RED] shouldBe TerminalColor.BrightRed
            TerminalColor.ansi.last() shouldBe TerminalColor.BrightWhite
        }
    }

    context("the colors of a theme") {
        test("match its roles on its own floor") {
            val colors = Colors.dark()
            val terminal = TerminalColors.of(colors)
            terminal.background shouldBe colors.surface.canvas
            terminal.ansi[1] shouldBe colors.status.critical.content
            terminal.ansi[0] shouldBe colors.fill.pressed
            TerminalColors.of(Colors.light()).ansi[0] shouldBe Colors.light().content.strong
        }

        test("are those the theme names") {
            val own = TerminalColors.of(Colors.dark()).copy(cursor = Color.Green)
            TerminalColors.of(Colors.light().copy(terminal = own)) shouldBeSameInstanceAs own
        }
    }

    context("replacing colors") {
        test("changes each color and no other") {
            val terminal = TerminalColors.of(Colors.dark())
            val known = terminal.named()
            TerminalColor.entries.forEach { color ->
                terminal.with(mapOf(color to Color.Cyan)).named() shouldBe known + (color to Color.Cyan)
            }
        }

        test("needs sixteen ANSI colors") {
            shouldThrow<IllegalArgumentException> { TerminalColors.of(Colors.dark()).copy(ansi = listOf(Color.Red)) }
        }
    }
})
