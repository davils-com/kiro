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

package com.davils.kiro.ui.effects.tiltcard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.card.CardSize
import com.davils.kiro.ui.components.card.CardStyleKey
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val SIDE: Int = 160
private const val PART: Int = 40
private const val EDGE: Float = 4f
private const val SETTLE: Long = 2_000L
private const val TILT: Float = 10f
private const val TITLE: String = "Quarterly report"

private val tokens: Theme = Theme.light()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showCard(theme: () -> Theme = { animated }) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme()) {
            Box(modifier = Modifier.testTag(TAG)) {
                TiltCard(modifier = Modifier.size(SIDE.dp)) {
                    Text(TITLE)
                    Box(modifier = Modifier.lift(depth = PART.dp).size(PART.dp).background(Color.Red))
                }
            }
        }
    }
    mainClock.advanceTimeBy(1L)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.picture(): ImageBitmap = onNodeWithTag(TAG).captureToImage()

private fun ImageBitmap.differencesTo(other: ImageBitmap): Int {
    val mine = toPixelMap()
    val theirs = other.toPixelMap()
    return (0 until width).sumOf { x -> (0 until height).count { y -> mine[x, y] != theirs[x, y] } }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.hoverCorner() {
    onNodeWithTag(TAG).performMouseInput { moveTo(Offset(x = width - EDGE, y = EDGE)) }
    mainClock.advanceTimeBy(1L)
}

@OptIn(ExperimentalTestApi::class)
class TiltCardTest : FunSpec({
    test("the default style takes the default card of the theme and its spatial spring") {
        val style = defaultTiltCardStyle(tokens)
        val cards = tokens.components.resolve(CardStyleKey, tokens)
        style.card shouldBe cards.resolve(theme = tokens, size = CardSize.Default)
        style.tilt shouldBe TILT
        defaultTiltCardStyle(tokens) shouldBe style
    }

    test("tilts towards the pointer and lays flat again when it leaves") {
        runComposeUiTest {
            showCard()
            val flat = picture()
            hoverCorner()
            picture().differencesTo(flat) shouldBeGreaterThan 0
            onNodeWithTag(TAG).performMouseInput { exit() }
            mainClock.advanceTimeBy(SETTLE)
            picture().differencesTo(flat) shouldBe 0
        }
    }

    test("lays flat again when a finger is lifted or the motion is reduced") {
        runComposeUiTest {
            showCard()
            val flat = picture()
            onNodeWithTag(TAG).performTouchInput { down(Offset(x = width - EDGE, y = EDGE)) }
            mainClock.advanceTimeBy(1L)
            picture().differencesTo(flat) shouldBeGreaterThan 0
            onNodeWithTag(TAG).performTouchInput { up() }
            mainClock.advanceTimeBy(SETTLE)
            picture().differencesTo(flat) shouldBe 0
        }
        runComposeUiTest {
            val theme = mutableStateOf(animated)
            showCard(theme = theme::value)
            hoverCorner()
            theme.value = reducedMotion
            mainClock.advanceTimeBy(SETTLE)
            val flat = picture()
            onNodeWithTag(TAG).performMouseInput { exit() }
            mainClock.advanceTimeBy(SETTLE)
            theme.value = animated
            mainClock.advanceTimeBy(SETTLE)
            picture().differencesTo(flat) shouldBe 0
        }
    }

    test("stays flat while the motion is reduced") {
        runComposeUiTest {
            showCard(theme = { reducedMotion })
            val flat = picture()
            hoverCorner()
            picture().differencesTo(flat) shouldBe 0
        }
    }

    test("keeps its content for a screen reader") {
        runComposeUiTest {
            showCard()
            hoverCorner()
            onNodeWithText(TITLE).assertIsDisplayed()
        }
    }
})
