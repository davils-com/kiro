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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.colorAt
import com.davils.kiro.ui.effects.fixture.countOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val ITEMS: Int = 3
private const val ITEM: String = "item"
private const val LAST: String = "${ITEM}2"
private const val FIRST: Int = 20
private const val SECOND: Int = 60
private const val THIRD: Int = 100
private const val MIDDLE: Int = 20
private const val SETTLED: Long = 1_000L
private const val EARLY: Long = 16L

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showItems(
    selected: () -> Int?,
    theme: Theme = Theme.light().let { light -> light.copy(motion = light.motion.copy(isReduced = true)) },
    focus: FocusRequester = FocusRequester(),
    count: () -> Int = { ITEMS },
    style: (MotionHighlightStyle) -> MotionHighlightStyle = { current -> current.copy(color = Color.Red) },
) {
    setContent {
        Themed(theme = theme) {
            val changed = style(motionHighlightStyle())
            MotionHighlight(modifier = Modifier.testTag(TAG), selectedIndex = selected(), style = changed) {
                Row {
                    repeat(count()) { index ->
                        val focusing = Modifier.focusRequester(focus).takeIf { index == 2 } ?: Modifier
                        Box(
                            modifier = Modifier
                                .highlightItem(index)
                                .then(focusing)
                                .focusable()
                                .size(40.dp)
                                .testTag("$ITEM$index"),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.colorAt(x: Int): Color = onNodeWithTag(TAG).colorAt(x = x, y = MIDDLE)

@OptIn(ExperimentalTestApi::class)
class MotionHighlightTest : FunSpec({
    test("the default style takes the hover fill, the medium radius and the leading spring") {
        val theme = Theme.light()
        val style = defaultMotionHighlightStyle(theme)
        style.color shouldBe theme.colors.fill.hover
        style.radius shouldBe theme.radii.md
        style.ringColor shouldBe theme.colors.stroke.focus
        style.ringWidth shouldBe theme.borders.thick
        style.movement shouldBe theme.motion.springOf(theme.motion.indicator.leading)
    }

    test("rests behind the selected item and shows nothing without one") {
        runComposeUiTest {
            var selected by mutableStateOf<Int?>(null)
            showItems(selected = { selected })
            colorAt(x = FIRST) shouldNotBe Color.Red
            selected = 1
            waitForIdle()
            colorAt(x = SECOND) shouldBe Color.Red
            colorAt(x = FIRST) shouldNotBe Color.Red
        }
    }

    test("moves to the item under the pointer and back to the selected one when it leaves") {
        runComposeUiTest {
            showItems(selected = { 0 })
            onNodeWithTag(LAST).performMouseInput { moveTo(center) }
            waitForIdle()
            colorAt(x = THIRD) shouldBe Color.Red
            colorAt(x = FIRST) shouldNotBe Color.Red
            onNodeWithTag(LAST).performMouseInput { exit() }
            waitForIdle()
            colorAt(x = FIRST) shouldBe Color.Red
        }
    }

    test("moves to the item that holds the focus and rings it") {
        runComposeUiTest {
            val focus = FocusRequester()
            showItems(selected = { 0 }, focus = focus, style = { current -> current.copy(ringColor = Color.Blue) })
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBe 0
            runOnIdle { focus.requestFocus() }
            waitForIdle()
            colorAt(x = THIRD) shouldNotBe Color.Blue
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
        }
    }

    test("travels between the items while the motion is not reduced") {
        runComposeUiTest {
            mainClock.autoAdvance = false
            var selected by mutableStateOf<Int?>(0)
            showItems(selected = { selected }, theme = animated)
            mainClock.advanceTimeBy(SETTLED)
            colorAt(x = FIRST) shouldBe Color.Red
            selected = 2
            mainClock.advanceTimeBy(EARLY)
            colorAt(x = THIRD) shouldNotBe Color.Red
            mainClock.advanceTimeBy(SETTLED)
            colorAt(x = THIRD) shouldBe Color.Red
        }
    }

    test("loses the highlight of a hovered item that is removed") {
        runComposeUiTest {
            val count = mutableStateOf(ITEMS)
            showItems(selected = { 0 }, count = count::value)
            onNodeWithTag(LAST).performMouseInput { moveTo(center) }
            waitForIdle()
            count.value = 2
            waitForIdle()
            colorAt(x = FIRST) shouldBe Color.Red
        }
    }

    test("draws a line around the highlight where a strong contrast leaves no fill") {
        val border = defaultMotionHighlightStyle(Theme.highContrast(isDark = false)).border
        border.width shouldBeGreaterThan 0.dp
        runComposeUiTest {
            val blue = Border(width = 2.dp, color = Color.Blue)
            showItems(selected = { 0 }, style = { current -> current.copy(border = blue) })
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
        }
    }

    test("shows a changed radius") {
        runComposeUiTest {
            showItems(selected = { 0 }, style = { current -> current.copy(color = Color.Red, radius = 20.dp) })
            onNodeWithTag(TAG).colorAt(x = 1, y = 1) shouldNotBe Color.Red
        }
        runComposeUiTest {
            showItems(selected = { 0 }, style = { current -> current.copy(color = Color.Red, radius = 0.dp) })
            onNodeWithTag(TAG).colorAt(x = 1, y = 1) shouldBe Color.Red
        }
    }
})
