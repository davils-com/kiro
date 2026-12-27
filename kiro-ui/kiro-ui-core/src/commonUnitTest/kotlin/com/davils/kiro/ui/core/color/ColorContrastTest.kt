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
import com.davils.kiro.ui.core.focus.FocusRing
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

private fun surfacesOf(colors: Colors): Map<String, Color> = with(colors.surface) {
    mapOf("the canvas" to canvas, "a sunken surface" to sunken, "a raised surface" to raised, "an overlay" to overlay)
}

private fun textsOf(colors: Colors): Map<String, Pair<Color, Color>> = with(colors) {
    val plain = surfacesOf(colors).flatMap { [name, surface] ->
        listOf(
            "strong text on $name" to (content.strong to surface),
            "running text on $name" to (content.default to surface),
            "subtle text on $name" to (content.subtle to surface),
            "accent text on $name" to (accent.content to surface),
        )
    }
    val statuses = mapOf(
        "info" to status.info,
        "success" to status.success,
        "warning" to status.warning,
        "critical" to status.critical,
    ).flatMap { [name, status] ->
        listOf(
            "$name text on its soft surface" to (status.content to status.soft),
            "$name text on the canvas" to (status.content to surface.canvas),
            "$name text on a raised surface" to (status.content to surface.raised),
            "text on solid $name" to (status.onSolid to status.solid),
        )
    }
    plain.toMap() +
        statuses.toMap() +
        mapOf(
            "subtle text on a soft fill" to (content.subtle to fill.soft),
            "subtle text on a hovered fill" to (content.subtle to fill.hover),
            "strong text on a soft fill" to (content.strong to fill.soft),
            "strong text on a hovered fill" to (content.strong to fill.hover),
            "strong text on a pressed fill" to (content.strong to fill.pressed),
            "text on the accent" to (accent.onSolid to accent.solid),
            "text on the hovered accent" to (accent.onSolid to accent.hover),
            "text on the pressed accent" to (accent.onSolid to accent.pressed),
            "accent text on the soft accent" to (accent.content to accent.soft),
        )
}

private fun marksOf(colors: Colors): Map<String, Pair<Color, Color>> = with(colors) {
    val lines = (surfacesOf(colors) + ("a soft fill" to fill.soft)).flatMap { [name, surface] ->
        listOf(
            "the border of a field on $name" to (stroke.field to surface),
            "the focus ring on $name" to (stroke.focus.copy(alpha = FocusRing().alpha) to surface),
            "a faint mark on $name" to (content.faint to surface),
        )
    }
    lines.toMap() +
        mapOf(
            "the accent on the canvas" to (accent.solid to surface.canvas),
            "the accent on a raised surface" to (accent.solid to surface.raised),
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
                check(mapOf("border" to (colors.stroke.default to colors.surface.canvas)), STRONG_MARK)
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
            val surfaces = listOf(
                colors.surface.canvas,
                colors.surface.raised,
                colors.surface.overlay,
                colors.fill.soft,
            )
            surfaces.distinct() shouldBe listOf(Color.Black)
            colors.accent.solid shouldBe Color.Cyan
            colors.accent.onSolid shouldBe Color.Black
            colors.content.strong shouldBe Color.White
            colors.content.faint shouldBe Color.Green
            colors.status.critical.content shouldBe Color.White
        }
    }
})
