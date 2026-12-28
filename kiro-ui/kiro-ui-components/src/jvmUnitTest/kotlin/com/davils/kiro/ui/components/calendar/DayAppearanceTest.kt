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

package com.davils.kiro.ui.components.calendar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.calendar.fixture.fixedDay
import com.davils.kiro.ui.core.Theme
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.shouldBe

private const val GLARE: Float = 0.05f
private const val READABLE: Float = 4.5f

private val themes: Map<String, Theme> = mapOf(
    "light" to Theme.light(),
    "dark" to Theme.dark(),
    "light with a strong contrast" to Theme.highContrast(isDark = false),
    "dark with a strong contrast" to Theme.highContrast(isDark = true),
)

private fun contrastOf(front: Color, back: Color): Float {
    val lights = listOf(front.compositeOver(back).luminance(), back.luminance())
    return (lights.max() + GLARE) / (lights.min() + GLARE)
}

private fun outside(role: DayRole): DayCell = DayCell(
    date = fixedDay,
    role = role,
    isToday = false,
    isOutside = true,
    isDisabled = false,
    isWeekStart = false,
    isWeekEnd = false,
    isTabbable = false,
    isFocusRequested = false,
)

private fun bandOf(cell: DayCell, style: CalendarDayStyle): Color =
    spanShapeOf(cell = cell, radius = 0.dp)?.let { style.rangeContainer } ?: Color.Transparent

class DayAppearanceTest : FunSpec({
    context("a day of another month can be read in every role") {
        withData(themes) { theme ->
            val style = CalendarStyles.Default.resolve(theme).day

            DayRole.entries.forEach { role ->
                val cell = outside(role)
                val colors = dayColorsOf(cell = cell, style = style)
                listOf(theme.colors.surface.canvas, theme.colors.surface.overlay).forEach { surface ->
                    val back = colors.container.default.compositeOver(bandOf(cell, style).compositeOver(surface))
                    withClue("$role on $surface") {
                        contrastOf(front = colors.content.default, back = back) shouldBeGreaterThanOrEqual READABLE
                    }
                }
            }
        }
    }

    test("a day of another month is gray only while it is not chosen") {
        val style = CalendarStyles.Default.resolve(Theme.light()).day

        dayColorsOf(cell = outside(DayRole.None), style = style).content.default shouldBe style.outsideContent
        dayColorsOf(cell = outside(DayRole.RangeEnd), style = style).content.default shouldBe style.selectedContent
    }
})
