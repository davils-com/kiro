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

package com.davils.kiro.ui.components.drawer

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pressChord
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val PANEL: String = "panel"
private const val TITLE: String = "Move goal"
private const val RESIZE: String = "Change the height"
private const val GROW: String = "Grow"

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.tall(): Dp {
    waitForIdle()
    val bounds = onNodeWithTag(PANEL).getBoundsInRoot()
    return bounds.height
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.show(side: Side) {
    setContent {
        Themed(reducedMotion) {
            Drawer(open = true, onOpenChange = {}, modifier = Modifier.testTag(PANEL), side = side) {
                DrawerHeader { DrawerTitle(TITLE) }
                Button(onClick = {}) { Text(TITLE + PANEL) }
            }
        }
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.tab() {
    val focused = onAllNodes(isFocused())
    focused.onLast().performKeyInput { pressKey(Key.Tab) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class DrawerKeysTest : FunSpec({
    context("the handle of a drawer with two heights") {
        mapOf(Side.Bottom to Key.DirectionUp, Side.Top to Key.DirectionDown).forEach { [side, taller] ->
            test("changes the height with the keyboard at the side $side") {
                runComposeUiTest {
                    show(side)
                    val half = tall()
                    val handle = onNodeWithContentDescription(RESIZE)
                    handle.requestFocus()

                    handle.pressChord(taller)
                    tall() shouldBe half
                    handle.performKeyInput { pressKey(taller) }
                    val full = tall()
                    full shouldBeGreaterThan half
                    handle.performKeyInput { pressKey(taller) }
                    tall() shouldBe full
                    handle.performKeyInput { pressKey(Key.MoveHome) }
                    tall() shouldBe half
                    handle.performKeyInput { pressKey(Key.MoveEnd) }
                    tall() shouldBe full
                }
            }
        }

        test("is reached before the content and again after it") {
            runComposeUiTest {
                show(Side.Bottom)
                val handle = onNodeWithContentDescription(RESIZE)
                val button = onNodeWithText(TITLE + PANEL)

                tab()
                handle.assertIsFocused()
                tab()
                button.assertIsFocused()
                tab()
                handle.assertIsFocused()
            }
        }

        test("changes the height for a screen reader") {
            runComposeUiTest {
                show(Side.Bottom)
                val half = tall()

                onNodeWithContentDescription(RESIZE).performSemanticsAction(SemanticsActions.SetProgress) { it(1f) }

                tall() shouldBeGreaterThan half
            }
        }
    }

    context("the label of the handle") {
        test("comes from the style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val style = drawerStyle().copy(handleLabel = GROW)
                        Drawer(open = true, onOpenChange = {}, style = style) { Text(TITLE) }
                    }
                }

                onNodeWithContentDescription(GROW).assertExists()
            }
        }
    }

    context("a drawer with one height") {
        test("has a handle that takes no focus") {
            runComposeUiTest {
                setContent {
                    Themed { Drawer(open = true, onOpenChange = {}, size = 200.dp) { Text(TITLE) } }
                }

                onNodeWithContentDescription(RESIZE).assertDoesNotExist()
            }
        }
    }
})
