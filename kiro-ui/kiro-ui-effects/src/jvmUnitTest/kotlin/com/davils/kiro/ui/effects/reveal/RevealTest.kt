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

package com.davils.kiro.ui.effects.reveal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.effects.fixture.REVEAL_SIDE
import com.davils.kiro.ui.effects.fixture.RevealSubject
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val EDGE: Int = 2
private const val FAR: Int = REVEAL_SIDE - EDGE
private const val MIDDLE: Int = REVEAL_SIDE / 2
private const val STARTED: Long = 250L
private const val DONE: Long = 2_000L

@OptIn(ExperimentalTestApi::class)
class RevealTest : FunSpec({
    test("opens from the press onto the new content and keeps the old one around it") {
        runComposeUiTest {
            val stage = RevealSubject(this)
            stage.show()
            stage.colorAt(EDGE) shouldBe Color.Red

            val corner = Offset(x = EDGE.toFloat(), y = EDGE.toFloat())
            onNodeWithTag(TAG).performMouseInput { click(position = corner) }
            mainClock.advanceTimeBy(STARTED)
            stage.colorAt(EDGE) shouldBe Color.Blue
            stage.colorAt(FAR) shouldBe Color.Red

            mainClock.advanceTimeBy(DONE)
            stage.colorAt(FAR) shouldBe Color.Blue
        }
    }

    test("opens in the middle after a key and at the place it is given") {
        runComposeUiTest {
            val stage = RevealSubject(this)
            stage.show()
            onNodeWithTag(TAG).performMouseInput { click(position = Offset(x = 1f, y = 1f)) }
            mainClock.advanceTimeBy(DONE)

            onNodeWithTag(TAG).performKeyInput { pressKey(Key.Enter) }
            mainClock.advanceTimeBy(STARTED)
            stage.colorAt(MIDDLE) shouldBe Color.Green
            stage.colorAt(EDGE) shouldBe Color.Blue
        }
        runComposeUiTest {
            val stage = RevealSubject(this)
            stage.show(origin = RevealOrigin.At(x = 1f, y = 1f))
            stage.step = 1
            mainClock.advanceTimeBy(STARTED)
            stage.colorAt(FAR) shouldBe Color.Blue
            stage.colorAt(EDGE) shouldBe Color.Red
        }
    }

    test("opens another circle when the content changes during a reveal and keeps both pictures") {
        runComposeUiTest {
            val stage = RevealSubject(this)
            stage.show(origin = RevealOrigin.At(x = 0f, y = 0f))
            stage.step = 1
            mainClock.advanceTimeBy(STARTED)
            stage.step = 2
            mainClock.advanceTimeByFrame()
            stage.colorAt(EDGE) shouldBe Color.Blue
            stage.colorAt(FAR) shouldBe Color.Red

            mainClock.advanceTimeBy(DONE)
            stage.colorAt(FAR) shouldBe Color.Green
        }
    }

    test("hands a press during a reveal to the new content") {
        runComposeUiTest {
            val stage = RevealSubject(this)
            stage.show()
            onNodeWithTag(TAG).performMouseInput { click(position = Offset(x = 1f, y = 1f)) }
            mainClock.advanceTimeByFrame()
            onNodeWithTag(TAG).performMouseInput { click(position = Offset(x = FAR.toFloat(), y = FAR.toFloat())) }
            stage.step shouldBe 2
        }
    }

    test("shows a change at once while the motion is reduced") {
        runComposeUiTest {
            val stage = RevealSubject(this)
            stage.show(theme = reducedMotion)
            stage.step = 1
            mainClock.advanceTimeByFrame()
            stage.colorAt(EDGE) shouldBe Color.Blue
            stage.colorAt(FAR) shouldBe Color.Blue
        }
    }

    test("takes its style from the theme and is a value") {
        val style = defaultRevealStyle(animated)
        RevealStyles.Default.resolve(animated) shouldBe style
        style.copy() shouldBe style
        style.copy(edge = 0.dp) shouldNotBe style
        style.hashCode() shouldBe style.copy().hashCode()
        "$style" shouldBe "RevealStyle(duration=700ms, easing=${style.easing}, edge=48.0.dp)"
        RevealOrigin.At(x = 0.5f, y = 0.5f) shouldBe RevealOrigin.Center
        RevealOrigin.Center.hashCode() shouldBe RevealOrigin.At(x = 0.5f, y = 0.5f).hashCode()
        "${RevealOrigin.Center}" shouldBe "At(x=0.5, y=0.5)"
    }
})
