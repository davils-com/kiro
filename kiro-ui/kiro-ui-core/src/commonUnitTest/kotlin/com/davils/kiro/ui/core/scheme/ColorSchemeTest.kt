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

package com.davils.kiro.ui.core.scheme

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.ColorRole
import com.davils.kiro.ui.core.color.Colors
import com.davils.kiro.ui.core.color.TerminalColor
import com.davils.kiro.ui.core.color.TerminalColors
import com.davils.kiro.ui.core.color.contrastTo
import com.davils.kiro.ui.core.color.hexColor
import com.davils.kiro.ui.core.color.roles
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val PLAIN: String = "Plain"

private const val READABLE: Float = 4.5f

private const val TOO_LONG: Int = ColorScheme.MAX_NAME_LENGTH + 1

private val unfit: List<String> = listOf("", " ", "x".repeat(TOO_LONG))

private val GRAY: Color = Color(0xFF45475A)

private fun baseOf(text: String): Map<BaseColor, Color> {
    val words = text.split(" ")
    val colors = words.map { hex -> checkNotNull(hexColor(hex)) }
    return BaseColor.entries.zip(colors).toMap()
}

private val night: ColorScheme = ColorScheme(
    name = "Night meadow",
    isDark = true,
    base = baseOf(
        "#181825 #1e1e2e #11111b #cdd6f4 #a6adc8 #313244 #b4befe #11111b #89b4fa #a6e3a1 #f9e2af #f38ba8",
    ),
)

private val day: ColorScheme = ColorScheme(
    name = "Day meadow",
    isDark = false,
    base = baseOf(
        "#f2f5ee #ffffff #e6ebdf #23301c #4d5a45 #ccd5c3 #3f6f2a #ffffff #1f5fa8 #2f7d32 #c77700 #b3261e",
    ),
)

class ColorSchemeTest : FunSpec({
    context("a scheme that names nothing") {
        test("looks like the theme of Kiro") {
            ColorScheme(name = PLAIN, isDark = true).theme() shouldBe Theme.dark()
            ColorScheme(name = PLAIN, isDark = false).theme() shouldBe Theme.light()
        }

        test("still does when its base colors are spelled out") {
            val complete = ColorScheme(name = PLAIN, isDark = true).complete()
            complete.base.keys.toList() shouldContainExactly BaseColor.entries
            complete.theme() shouldBe Theme.dark()
        }
    }

    context("the base colors") {
        test("are found by their names") {
            BaseColor.entries.map { color -> BaseColor.of(color.key) } shouldContainExactly BaseColor.entries
            BaseColor.of("primary").shouldBeNull()
        }

        test("show as they are in their roles") {
            val roles = night.colors.roles()
            BaseColor.entries.forEach { color -> roles.getValue(color.role) shouldBe night.colorOf(color) }
        }

        test("change what follows from them and nothing else") {
            val colors = ColorScheme(name = "Red", isDark = true, base = mapOf(BaseColor.Accent to Color.Red)).colors
            val kiro = Colors.dark()
            colors.accent.solid shouldBe Color.Red
            colors.accent.hover shouldNotBe kiro.accent.hover
            colors.chart.first shouldNotBe kiro.chart.first
            colors.surface shouldBe kiro.surface
            colors.fill shouldBe kiro.fill
            colors.status shouldBe kiro.status
        }
    }

    context("what follows from the base colors") {
        withData(nameFn = ColorScheme::name, ts = listOf(night, day)) { scheme ->
            scheme.weaknesses().shouldBeEmpty()
            scheme.terminalWeaknesses().shouldBeEmpty()
        }

        test("keeps the hue of a status on its soft surface") {
            val critical = night.colors.status.critical
            critical.content.contrastTo(critical.soft) shouldBeGreaterThanOrEqual READABLE
            critical.soft.red shouldNotBe critical.soft.blue
            (critical.soft.red > critical.soft.green) shouldBe true
        }
    }

    context("a scheme that names more") {
        test("takes a role as it is") {
            val scheme = night.copy(roles = mapOf(ColorRole.FillHover to Color.Magenta))
            scheme.colors.fill.hover shouldBe Color.Magenta
            scheme.colors.fill.soft shouldBe night.colors.fill.soft
        }

        test("names the colors of a terminal") {
            night.colors.terminal.shouldBeNull()
            val terminal = night.copy(terminal = mapOf(TerminalColor.Cursor to Color.Yellow)).colors.terminal
            terminal.shouldNotBeNull().cursor shouldBe Color.Yellow
            terminal.ansi shouldBe TerminalColors.of(night.colors).ansi
        }

        test("is told what is hard to read") {
            val weak = night.copy(base = night.base + (BaseColor.Subtle to GRAY)).weaknesses()
            weak.map(WeakContrast<ColorRole>::front).distinct() shouldContain ColorRole.ContentSubtle
            weak.all { pair -> pair.contrast < pair.required } shouldBe true
        }

        test("is told what is hard to read in a terminal, but not that black is dark") {
            val floor = TerminalColors.of(night.colors).background
            val faint = mapOf(
                TerminalColor.Foreground to GRAY,
                TerminalColor.Red to floor,
                TerminalColor.Black to floor,
                TerminalColor.SelectionText to TerminalColors.of(night.colors).selection,
            )
            val weak = night.copy(terminal = faint).terminalWeaknesses()
            weak.map(WeakContrast<TerminalColor>::front) shouldBe
                listOf(TerminalColor.Foreground, TerminalColor.SelectionText, TerminalColor.Red)
            weak.first().back shouldBe TerminalColor.Background
        }
    }

    context("the name of a scheme") {
        withData(nameFn = { name -> "of ${name.length} characters" }, ts = unfit) { name ->
            ColorScheme.isNameValid(name) shouldBe false
            shouldThrow<IllegalArgumentException> { ColorScheme(name = name, isDark = true) }
        }
    }
})
