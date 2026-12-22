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

package com.davils.kiro.ui.effects.pixelimage

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.colorAt
import com.davils.kiro.ui.effects.fixture.countOf
import com.davils.kiro.ui.effects.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val DURATION: Long = 1_000L
private const val SIDE: Int = 80
private const val COLUMNS: Int = 12
private const val ROWS: Int = 8
private const val DURATIONS: Int = 4
private const val EDGE: Int = 2
private const val PORTRAIT: String = "A portrait"

private val tokens: Theme = Theme.light()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showPixels(
    theme: Theme = animated,
    playback: EffectPlayback = EffectPlayback(),
    order: PixelOrder = PixelOrder.Random,
    painter: () -> Painter = { ColorPainter(Color.Red) },
    direction: LayoutDirection = LayoutDirection.Ltr,
) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme) {
            val style = pixelImageStyle().copy(
                duration = DURATION.milliseconds,
                coverColor = Color.Blue,
                order = order,
                easing = { fraction -> fraction },
            )
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                PixelImage(
                    painter = painter(),
                    contentDescription = PORTRAIT,
                    modifier = Modifier.testTag(TAG).size(SIDE.dp),
                    playback = playback,
                    style = style,
                )
            }
        }
    }
    mainClock.advanceTimeBy(DURATION / COLUMNS)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.shown(): Int = onNodeWithTag(TAG).countOf(Color.Red)

@OptIn(ExperimentalTestApi::class)
class PixelImageTest : FunSpec({
    test("the default style takes its cover color and its duration from the theme") {
        val style = defaultPixelImageStyle(tokens)
        style.columns shouldBe COLUMNS
        style.rows shouldBe ROWS
        style.order shouldBe PixelOrder.Random
        style.coverColor shouldBe tokens.colors.fill.soft
        style.duration shouldBe tokens.motion.durations.long * DURATIONS
        style.easing shouldBe tokens.motion.easings.standard
    }

    test("lets the picture appear block by block and then stays whole") {
        runComposeUiTest {
            showPixels()
            val early = shown()
            mainClock.advanceTimeBy(DURATION / 2)
            val middle = shown()
            mainClock.advanceTimeBy(DURATION)
            val whole = shown()
            middle shouldBeGreaterThan early
            whole shouldBe SIDE * SIDE
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBe 0
        }
    }

    test("appears row by row from the top") {
        runComposeUiTest {
            showPixels(order = PixelOrder.Rows)
            mainClock.advanceTimeBy(DURATION / 2)
            val node = onNodeWithTag(TAG)
            node.colorAt(x = SIDE / 2, y = EDGE) shouldBe Color.Red
            node.colorAt(x = SIDE / 2, y = SIDE - EDGE) shouldBe Color.Blue
        }
    }

    test("lets another picture appear block by block again") {
        runComposeUiTest {
            val painter = mutableStateOf(ColorPainter(Color.Red))
            showPixels(painter = painter::value)
            mainClock.advanceTimeBy(DURATION * 2)
            painter.value = ColorPainter(Color.Green)
            mainClock.advanceTimeBy(DURATION / COLUMNS)

            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
        }
    }

    test("appears from the start, also from right to left") {
        runComposeUiTest {
            showPixels(order = PixelOrder.Columns, direction = LayoutDirection.Rtl)
            mainClock.advanceTimeBy(DURATION / 2)

            val node = onNodeWithTag(TAG)
            node.colorAt(x = SIDE - EDGE, y = SIDE / 2) shouldBe Color.Red
            node.colorAt(x = EDGE, y = SIDE / 2) shouldBe Color.Blue
        }
    }

    test("is whole at once while the motion is reduced and holds with its playback") {
        runComposeUiTest {
            showPixels(theme = reducedMotion)
            shown() shouldBe SIDE * SIDE
        }
        runComposeUiTest {
            val playback = EffectPlayback()
            showPixels(playback = playback)
            playback.pause()
            mainClock.advanceTimeBy(DURATION / COLUMNS)
            val held = shown()
            mainClock.advanceTimeBy(DURATION)
            shown() shouldBe held
            held shouldBeLessThan SIDE * SIDE
        }
    }

    test("is a picture with its description from the start") {
        runComposeUiTest {
            showPixels()
            val node = onNodeWithTag(TAG)
            node.assertContentDescriptionEquals(PORTRAIT)
            node.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
        }
    }
})
