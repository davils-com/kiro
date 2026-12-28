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

package com.davils.kiro.ui.effects.cursor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.colorAt
import com.davils.kiro.ui.effects.fixture.countOf
import com.davils.kiro.ui.effects.fixture.leftOf
import com.davils.kiro.ui.effects.fixture.reducedMotion
import com.davils.kiro.ui.effects.fixture.runCountingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import java.awt.GraphicsEnvironment

private const val NAME: String = "Mara"
private const val MESSAGE: String = "Looks good"
private const val CONTENT: String = "content"
private const val PLACE: Float = 60f
private const val TIP: Int = 62
private const val HALF: Float = 0.5f
private const val FAR: Float = 100f
private const val FAR_TIP: Int = 102
private const val SETTLED: Long = 2_000L

private val tokens: Theme = Theme.light()

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showCursor(
    isReplacing: Boolean = true,
    message: String? = MESSAGE,
    direction: LayoutDirection = LayoutDirection.Ltr,
    theme: Theme = reducedMotion,
    pressedScale: Float = 1f,
    onClick: () -> Unit = {},
) {
    setContent {
        Themed(theme = theme) {
            val looks = cursorStyle().copy(
                labelColor = Color.Blue,
                messageColor = Color.Green,
                pressedScale = pressedScale,
            )
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Cursor(
                    modifier = Modifier.size(200.dp).testTag(TAG),
                    name = NAME,
                    message = message,
                    isReplacing = isReplacing,
                    style = looks,
                    pointer = { Box(modifier = Modifier.size(10.dp).background(Color.Red)) },
                ) {
                    Box(modifier = Modifier.clickable(onClick = onClick).testTag(CONTENT))
                }
            }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.hover() {
    onNodeWithTag(TAG).performMouseInput { moveTo(Offset(x = PLACE, y = PLACE)) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class CursorTest : FunSpec({
    test("the default style takes its sizes, its colors and its texts from the theme") {
        val style = defaultCursorStyle(tokens)
        style.pointerSize shouldBe tokens.spacing(steps = 5f)
        style.labelDistance shouldBe tokens.spacing(steps = 4f)
        style.labelColor shouldBe tokens.colors.accent.solid
        style.labelContentColor shouldBe tokens.colors.accent.onSolid
        style.messageColor shouldBe tokens.colors.surface.raised
        style.messageBorder.color shouldBe tokens.colors.stroke.default
        style.outlineWidth shouldBe tokens.borders.thin
    }

    test("shows the pointer, the name and the message where the pointer is and hides them when it leaves") {
        runComposeUiTest {
            showCursor()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBe 0
            hover()
            onNodeWithTag(TAG).colorAt(x = TIP, y = TIP) shouldBe Color.Red
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
            onNodeWithTag(TAG).countOf(Color.Green) shouldBeGreaterThan 0
            onNodeWithTag(TAG).performMouseInput { exit() }
            waitForIdle()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBe 0
        }
    }

    test("hides the pointer when a finger is lifted and follows it from right to left") {
        runComposeUiTest {
            showCursor(direction = LayoutDirection.Rtl)
            onNodeWithTag(TAG).performTouchInput { down(Offset(x = PLACE, y = PLACE)) }
            waitForIdle()
            onNodeWithTag(TAG).colorAt(x = TIP, y = TIP) shouldBe Color.Red
            onNodeWithTag(TAG).performTouchInput { up() }
            waitForIdle()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBe 0
        }
    }

    test("leaves the pointer of the system alone and shows only the name unless it replaces it") {
        runComposeUiTest {
            showCursor(isReplacing = false, message = null)
            hover()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBe 0
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
            onNodeWithTag(TAG).countOf(Color.Green) shouldBe 0
        }
    }

    test("keeps its content usable and hides itself from a screen reader") {
        val clicks = runCountingComposeUiTest { count ->
            showCursor(onClick = count)
            hover()
            onNodeWithTag(CONTENT).performClick()
            onAllNodesWithText(NAME).fetchSemanticsNodes().size shouldBe 0
        }
        clicks shouldBe 1
    }

    test("the pointer gives way while a button is pressed") {
        runComposeUiTest {
            showCursor(pressedScale = HALF)
            hover()
            val released = onNodeWithTag(TAG).countOf(Color.Red)
            onNodeWithTag(TAG).performMouseInput { press() }
            waitForIdle()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBeLessThan released
            onNodeWithTag(TAG).performMouseInput { release() }
            waitForIdle()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBe released
        }
    }

    test("the name trails behind the pointer, which stays where the pointer of the system is") {
        runComposeUiTest {
            showCursor(message = null, theme = animated)
            hover()
            mainClock.autoAdvance = false
            onNodeWithTag(TAG).performMouseInput { moveTo(Offset(x = FAR, y = PLACE)) }
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            onNodeWithTag(TAG).colorAt(x = FAR_TIP, y = TIP) shouldBe Color.Red
            val trailing = onNodeWithTag(TAG).leftOf(Color.Blue)
            mainClock.advanceTimeBy(SETTLED)
            onNodeWithTag(TAG).leftOf(Color.Blue) shouldBeGreaterThan trailing
        }
    }

    test("hides the pointer of the system where the platform allows it") {
        (hiddenPointer() == null) shouldBe GraphicsEnvironment.isHeadless()
    }
})
