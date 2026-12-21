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

package com.davils.kiro.ui.effects.tiltpin

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.colorAt
import com.davils.kiro.ui.effects.fixture.countOf
import com.davils.kiro.ui.effects.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SIDE: Int = 120
private const val ROOM: Int = 120
private const val EDGE: Int = 2
private const val SETTLE: Long = 2_000L
private const val FRAMES: Long = 100L
private const val LINE_STEPS: Float = 12f
private const val LABEL: String = "Lisbon office"
private const val PIN: String = "pin"
private const val INSIDE: String = "inside"

private val tokens: Theme = Theme.light()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showPin(theme: Theme = animated) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme) {
            val style = tiltPinStyle().copy(labelColor = Color.Red, lineColor = Color.Blue)
            Box(modifier = Modifier.testTag(TAG).padding(top = ROOM.dp)) {
                TiltPin(label = LABEL, modifier = Modifier.testTag(PIN), style = style) {
                    val inside = Modifier
                        .testTag(INSIDE)
                        .size(SIDE.dp)
                        .background(Color.Green)
                        .focusable()
                    Box(modifier = inside)
                }
            }
        }
    }
    mainClock.advanceTimeBy(1L)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.label(): Int = onNodeWithTag(TAG).countOf(Color.Red)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.corner(): Color = onNodeWithTag(TAG).colorAt(x = EDGE, y = ROOM + SIDE - EDGE)

@OptIn(ExperimentalTestApi::class)
class TiltPinTest : FunSpec({
    test("the default style takes its line, its label and its spring from the theme") {
        val style = defaultTiltPinStyle(tokens)
        style.lineLength shouldBe tokens.spacing(steps = LINE_STEPS)
        style.lineWidth shouldBe tokens.borders.thin
        style.lineColor shouldBe tokens.colors.content.strong
        style.labelContentColor shouldBe tokens.colors.surface.canvas
        defaultTiltPinStyle(tokens) shouldBe style
    }

    test("raises its pin and tilts back under the pointer and lays flat again when it leaves") {
        runComposeUiTest {
            showPin()
            corner() shouldBe Color.Green
            label() shouldBe 0
            onNodeWithTag(PIN).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(SETTLE)
            label() shouldBeGreaterThan 0
            corner() shouldNotBe Color.Green
            onNodeWithTag(PIN).performMouseInput { exit() }
            mainClock.advanceTimeBy(SETTLE)
            label() shouldBe 0
            corner() shouldBe Color.Green
        }
    }

    test("raises its pin while the focus is inside") {
        runComposeUiTest {
            showPin()
            onNodeWithTag(INSIDE).requestFocus()
            mainClock.advanceTimeBy(SETTLE)
            label() shouldBeGreaterThan 0
        }
    }

    test("shows its pin at once and stays flat while the motion is reduced") {
        runComposeUiTest {
            showPin(theme = reducedMotion)
            onNodeWithTag(PIN).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(FRAMES)
            label() shouldBeGreaterThan 0
            corner() shouldBe Color.Green
        }
    }

    test("is named by its label for a screen reader") {
        runComposeUiTest {
            showPin()
            onNodeWithTag(PIN).assertContentDescriptionEquals(LABEL)
        }
    }
})
