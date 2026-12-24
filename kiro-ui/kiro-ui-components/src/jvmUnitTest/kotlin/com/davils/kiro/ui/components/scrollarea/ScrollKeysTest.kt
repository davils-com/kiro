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

package com.davils.kiro.ui.components.scrollarea

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.fixture.RightToLeft
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pixelsOf
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

private const val NAME: String = "Report"
private const val STEP: Int = 40
private const val PAGE: Int = 100
private const val END: Int = 900
private const val SHORT_STEP: Int = 7
private val PLACE = Modifier.size(PAGE.dp)
private val TALL = Modifier.size(width = 50.dp, height = 1_000.dp)
private val WIDE = Modifier.size(width = 1_000.dp, height = 50.dp)

private fun ComposeUiTest.press(key: Key) {
    onRoot().performKeyInput { pressKey(key) }
    waitForIdle()
}

private fun ComposeUiTest.placesAfter(keys: List<Key>, state: ScrollState): List<Int> = keys.map { key ->
    press(key)
    state.value
}

private fun ComposeUiTest.colors(): List<Color> = pixelsOf(TAG).buffer.map(::Color)

@Composable
private fun Report(state: ScrollState, label: String? = NAME, style: ScrollAreaStyle = scrollAreaStyle()) {
    ScrollArea(modifier = PLACE, verticalState = state, label = label, style = style) { Box(TALL) }
}

@Composable
private fun Strip(state: ScrollState) {
    ScrollArea(modifier = PLACE, direction = ScrollDirection.Horizontal, horizontalState = state, label = NAME) {
        Box(WIDE)
    }
}

class ScrollKeysTest : FunSpec({
    context("an area with a name") {
        test("is a stop of the Tab key, and its keys scroll it") {
            val state = ScrollState(0)
            runComposeUiTest {
                setContent { Themed { Report(state) } }
                press(Key.Tab)

                onNodeWithContentDescription(NAME).assertIsFocused()
                val keys = listOf(
                    Key.DirectionDown,
                    Key.PageDown,
                    Key.DirectionUp,
                    Key.PageUp,
                    Key.MoveEnd,
                    Key.MoveHome,
                )
                placesAfter(keys = keys, state = state) shouldContainExactly listOf(STEP, STEP + PAGE, PAGE, 0, END, 0)
            }
        }

        test("goes sideways by the arrows") {
            val state = ScrollState(0)
            val keys = listOf(Key.DirectionRight, Key.DirectionRight, Key.DirectionLeft, Key.DirectionDown)
            runComposeUiTest {
                setContent { Themed { Strip(state) } }
                press(Key.Tab)
                placesAfter(keys = keys, state = state) shouldContainExactly listOf(STEP, STEP * 2, STEP, STEP)
            }
        }

        test("goes the other way in a language written from right to left") {
            val state = ScrollState(0)
            val keys = listOf(Key.DirectionRight, Key.DirectionLeft, Key.DirectionLeft, Key.DirectionRight)
            runComposeUiTest {
                setContent { RightToLeft { Strip(state) } }
                press(Key.Tab)
                placesAfter(keys = keys, state = state) shouldContainExactly listOf(0, STEP, STEP * 2, STEP)
            }
        }

        test("is no stop while everything in it is in view") {
            runComposeUiTest {
                setContent { Themed { ScrollArea(modifier = PLACE, label = NAME) { Box(Modifier.size(10.dp)) } } }
                press(Key.Tab)
                onAllNodes(isFocused()).assertCountEquals(0)
            }
        }

        test("leaves the page the keys it has no use for") {
            val left = mutableListOf<Key>()
            runComposeUiTest {
                setContent {
                    Themed {
                        val page = Modifier.onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) left += event.key
                            false
                        }
                        Box(page) { Report(ScrollState(0)) }
                    }
                }
                press(Key.Tab)
                press(Key.DirectionDown)
                left.shouldBeEmpty()

                press(Key.PageUp)
                press(Key.PageUp)
                press(Key.A)
                onRoot().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.PageDown) } }
                left shouldContainExactly listOf(Key.PageUp, Key.A, Key.CtrlLeft, Key.PageDown)
            }
        }

        test("shows its focus in the look of its style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val style = scrollAreaStyle().copy(focusRing = Border(width = 4.dp, color = Color.Red))
                        Box(Modifier.testTag(TAG).padding(10.dp)) { Report(state = ScrollState(0), style = style) }
                    }
                }
                colors() shouldNotContain Color.Red
                press(Key.Tab)
                colors() shouldContain Color.Red
            }
        }

        test("scrolls by the step of its style") {
            val state = ScrollState(0)
            runComposeUiTest {
                setContent { Themed { Report(state = state, style = scrollAreaStyle().copy(keyStep = SHORT_STEP.dp)) } }
                press(Key.Tab)
                press(Key.DirectionDown)
                state.value shouldBe SHORT_STEP
            }
        }
    }

    context("an area without a name") {
        test("is no stop of the Tab key") {
            runComposeUiTest {
                setContent { Themed { Report(state = ScrollState(0), label = null) } }
                press(Key.Tab)
                onAllNodes(isFocused()).assertCountEquals(0)
            }
        }
    }

    context("a list with a name") {
        test("goes to the end of its last item, however tall it is") {
            val state = LazyListState()
            runComposeUiTest {
                setContent {
                    Themed {
                        LazyScrollArea(modifier = PLACE, state = state, label = NAME) { items(count = 3) { Box(TALL) } }
                    }
                }
                press(Key.Tab)
                onNodeWithContentDescription(NAME).assertIsFocused()
                press(Key.MoveEnd)
                state.canScrollForward shouldBe false
                press(Key.DirectionUp)
                state.canScrollForward shouldBe true
                press(Key.MoveHome)
                state.canScrollBackward shouldBe false
            }
        }

        test("goes sideways when it is a row") {
            val state = LazyListState()
            runComposeUiTest {
                setContent {
                    Themed {
                        LazyScrollArea(
                            modifier = PLACE,
                            state = state,
                            orientation = Orientation.Horizontal,
                            label = NAME,
                        ) { items(count = 3) { Box(WIDE) } }
                    }
                }
                press(Key.Tab)
                press(Key.DirectionRight)
                state.firstVisibleItemScrollOffset shouldBe STEP
            }
        }
    }

    context("styles") {
        test("follow the spacing, the borders and the focus color of the theme") {
            val light = Theme.light()
            val style = ScrollAreaStyles.Default.resolve(light)

            style.keyStep shouldBe STEP.dp
            style.focusRing shouldBe Border(width = light.borders.thick, color = light.colors.stroke.focus)
        }
    }
})
