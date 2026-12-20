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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.SystemPalette
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThanOrEqual
import io.kotest.matchers.shouldBe

private const val TEXT: Float = 4.5f

private const val MARK: Float = 3f

private const val STRONG_TEXT: Float = 7f

private const val STRONG_MARK: Float = 4.5f

private const val GLARE: Float = 0.05f

private val palette = SystemPalette(
    background = Color.Black,
    foreground = Color.White,
    control = Color.Black,
    controlForeground = Color.Yellow,
    highlight = Color.Cyan,
    highlightForeground = Color.Black,
    disabledForeground = Color.Green,
)

private fun contrastOf(front: Color, back: Color): Float {
    val lights = listOf(front.compositeOver(back), back).map { color -> color.luminance() + GLARE }
    return lights.max() / lights.min()
}

private fun textsOf(colors: Colors): Map<String, Pair<Color, Color>> = with(colors) {
    val surfaces = mapOf(
        "background" to background,
        "card" to card,
        "popover" to popover,
        "sidebar" to sidebar.background,
    )
    val plain = surfaces.flatMap { [name, surface] ->
        listOf("foreground on $name" to (foreground to surface), "muted text on $name" to (mutedForeground to surface))
    }
    plain.toMap() +
        mapOf(
            "muted text on muted" to (mutedForeground to muted),
            "primary" to (primaryForeground to primary),
            "secondary" to (secondaryForeground to secondary),
            "accent" to (accentForeground to accent),
            "destructive" to (destructive to background),
            "sidebar" to (sidebar.foreground to sidebar.background),
            "sidebar primary" to (sidebar.primaryForeground to sidebar.primary),
            "sidebar accent" to (sidebar.accentForeground to sidebar.accent),
            "info" to (status.info.foreground to status.info.surface),
            "success" to (status.success.foreground to status.success.surface),
            "warning" to (status.warning.foreground to status.warning.surface),
            "error" to (status.error.foreground to status.error.surface),
        )
}

private fun marksOf(colors: Colors): Map<String, Pair<Color, Color>> = with(colors) {
    mapOf(
        "input on background" to (input to background),
        "input on card" to (input to card),
        "input on popover" to (input to popover),
        "input on muted" to (input to muted),
        "ring on background" to (ring to background),
        "ring on card" to (ring to card),
        "ring on muted" to (ring to muted),
        "ring in the sidebar" to (sidebar.ring to sidebar.background),
        "primary on background" to (primary to background),
        "primary on card" to (primary to card),
    )
}

private fun check(pairs: Map<String, Pair<Color, Color>>, least: Float) {
    pairs.forEach { [name, pair] ->
        withClue(name) { contrastOf(front = pair.first, back = pair.second) shouldBeGreaterThanOrEqual least }
    }
}

class ColorContrastTest : FunSpec({
    context("the contrast of the colors") {
        listOf("light" to Colors.light(), "dark" to Colors.dark()).forEach { [name, colors] ->
            test("is enough for texts and marks in the $name colors") {
                check(textsOf(colors), TEXT)
                check(marksOf(colors), MARK)
            }
        }

        listOf("light" to Colors.light(Contrast.High), "dark" to Colors.dark(Contrast.High)).forEach { [name, colors] ->
            test("is strong in the $name colors of high contrast") {
                check(textsOf(colors), STRONG_TEXT)
                check(marksOf(colors), STRONG_MARK)
                check(mapOf("border" to (colors.border to colors.background)), STRONG_MARK)
            }
        }
    }

    context("a theme of high contrast") {
        test("rings the focus fully and draws thicker borders") {
            val theme = Theme.highContrast(isDark = true)

            theme.contrast shouldBe Contrast.High
            theme.isDark shouldBe true
            theme.colors shouldBe Colors.dark(Contrast.High)
            theme.focusRing.alpha shouldBe 1f
            (theme.borders.thin > Theme.dark().borders.thin) shouldBe true
            Theme.highContrast(isDark = false).colors shouldBe Colors.light(Contrast.High)
        }

        test("takes the colors a person chose in the system and no other") {
            val theme = Theme.of(palette)
            val colors = theme.colors

            theme.isDark shouldBe true
            theme.contrast shouldBe Contrast.High
            listOf(colors.background, colors.card, colors.popover, colors.muted).distinct() shouldBe listOf(Color.Black)
            colors.primary shouldBe Color.Cyan
            colors.secondaryForeground shouldBe Color.Yellow
            colors.status.error.foreground shouldBe Color.White
        }
    }
})
