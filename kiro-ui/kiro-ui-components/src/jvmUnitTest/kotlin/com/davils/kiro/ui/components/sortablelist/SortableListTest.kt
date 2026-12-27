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

package com.davils.kiro.ui.components.sortablelist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.pressChord
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.testing.AnnouncerMock
import com.davils.kiro.ui.icons.lucide.GripVertical
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ALPHA: String = "Alpha"
private const val BETA: String = "Beta"
private const val GAMMA: String = "Gamma"
private const val DELTA: String = "Delta"
private const val GRIP: String = "grip"
private const val DRAG_STEP: Float = 15f
private const val DRAG_STEPS: Int = 6
private const val POSITION: Int = 2
private const val COUNT: Int = 3
private const val KEYS: String = "Use the arrow keys to move it, Space to drop it, Escape to put it back."
private const val REORDER_ALPHA: String = "Reorder Alpha"
private const val REORDER_BETA: String = "Reorder Beta"
private const val BETA_FIRST: String = "Beta Alpha Gamma"

@Composable
private fun Letters(log: (String) -> Unit, enabled: Boolean = true) {
    var letters by remember { mutableStateOf(listOf(ALPHA, BETA, GAMMA)) }
    SortableList(
        onMove = { from, to ->
            letters = letters.moved(from = from, to = to)
            log(letters.joinToString(separator = " "))
        },
        enabled = enabled,
    ) {
        letters.forEach { letter -> item(key = letter, label = letter) { Text(text = letter) } }
    }
}

@Composable
private fun Grouped(log: (String) -> Unit) {
    var letters by remember { mutableStateOf(listOf(ALPHA, BETA, GAMMA, DELTA)) }
    SortableList(
        onMove = { from, to ->
            letters = letters.moved(from = from, to = to)
            log(letters.joinToString(separator = " "))
        },
    ) {
        group(label = "First") {
            letters.take(n = 2).forEach { letter -> item(key = letter, label = letter) { Text(text = letter) } }
        }
        group(label = "Second") {
            letters.drop(n = 2).forEach { letter -> item(key = letter, label = letter) { Text(text = letter) } }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(name: String, key: Key) {
    onNodeWithContentDescription("Reorder $name").performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.topOf(text: String): Dp = onNodeWithText(text).getUnclippedBoundsInRoot().top

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.countOf(tag: String): Int =
    onAllNodesWithTag(testTag = tag, useUnmergedTree = true).fetchSemanticsNodes().size

private fun AnnouncerMock.said(): List<String> = announcements.map { announcement -> announcement.first }

@OptIn(ExperimentalTestApi::class)
class SortableListTest : FunSpec({
    val light = Theme.light()
    val style = SortableListStyles.Default.resolve(light)

    context("styles") {
        test("take the sizes, the colors, the handle and the motion from the theme") {
            style.rowHeight shouldBe light.sizes.lg.height
            style.rowColor shouldBe light.colors.surface.canvas
            style.rowBorder.color shouldBe light.colors.stroke.default
            style.grabbedColor shouldBe light.colors.fill.soft
            style.grabbedBorder.color shouldBe light.colors.stroke.strong
            style.contentColor shouldBe light.colors.content.strong
            style.handle shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Ghost, ButtonSize.IconSm)
            style.handleIcon shouldBe Lucide.GripVertical
        }

        test("speak the language of the theme") {
            val german = SortableListStyles.Default.resolve(light.copy(formats = formatsOf("de")))

            style.handleLabel(BETA) shouldBe REORDER_BETA
            style.grabbedText(BETA, POSITION, COUNT) shouldBe "Beta picked up, position 2 of 3. $KEYS"
            style.movedText(BETA, POSITION, COUNT) shouldBe "Beta moved to position 2 of 3"
            style.droppedText(BETA, POSITION, COUNT) shouldBe "Beta dropped at position 2 of 3"
            style.cancelledText(BETA, POSITION, COUNT) shouldBe "Beta put back at position 2 of 3"
            german.handleLabel(BETA) shouldBe "Beta verschieben"
            german.movedText(BETA, POSITION, COUNT) shouldBe "Beta auf Position 2 von 3 verschoben"
        }
    }

    context("keys") {
        test("pick a row up, move it, drop it and say every step") {
            val moves = mutableListOf<String>()
            announcing(content = { Letters(log = moves::add) }) { announcer ->
                val handle = onNodeWithContentDescription(REORDER_BETA)
                handle.requestFocus()
                handle.assertIsNotSelected()
                press(name = BETA, key = Key.Spacebar)
                handle.assertIsSelected()
                handle.pressChord(Key.DirectionDown)
                waitForIdle()
                press(name = BETA, key = Key.DirectionDown)
                handle.assertIsFocused()
                press(name = BETA, key = Key.DirectionDown)
                press(name = BETA, key = Key.DirectionUp)
                press(name = BETA, key = Key.DirectionUp)
                handle.assertIsFocused()
                press(name = BETA, key = Key.Spacebar)
                handle.assertIsNotSelected()
                (topOf(BETA) < topOf(ALPHA)) shouldBe true

                announcer.said() shouldBe listOf(
                    "Beta picked up, position 2 of 3. $KEYS",
                    "Beta moved to position 3 of 3",
                    "Beta moved to position 2 of 3",
                    "Beta moved to position 1 of 3",
                    "Beta dropped at position 1 of 3",
                )
                findings() shouldBe emptyList()
            }

            moves shouldBe listOf("Alpha Gamma Beta", "Alpha Beta Gamma", BETA_FIRST)
        }

        test("put a row back with Escape and leave the rows alone while none is picked up") {
            val moves = mutableListOf<String>()
            announcing(content = { Letters(log = moves::add) }) { announcer ->
                onNodeWithContentDescription(REORDER_ALPHA).requestFocus()
                press(name = ALPHA, key = Key.DirectionDown)
                press(name = ALPHA, key = Key.Escape)
                moves shouldBe emptyList()
                press(name = ALPHA, key = Key.Enter)
                press(name = ALPHA, key = Key.DirectionDown)
                press(name = ALPHA, key = Key.DirectionDown)
                press(name = ALPHA, key = Key.Escape)
                onNodeWithContentDescription(REORDER_ALPHA).assertIsNotSelected()

                announcer.said().last() shouldBe "Alpha put back at position 1 of 3"
            }

            moves shouldBe listOf(BETA_FIRST, "Beta Gamma Alpha", "Alpha Beta Gamma")
        }

        test("put a row back below the row it came from when others came in the meantime") {
            var letters by mutableStateOf(listOf(ALPHA, BETA, GAMMA))
            runComposeUiTest {
                setContent {
                    Themed {
                        SortableList(onMove = { from, to -> letters = letters.moved(from = from, to = to) }) {
                            letters.forEach { letter -> item(key = letter, label = letter) { Text(text = letter) } }
                        }
                    }
                }

                onNodeWithContentDescription(REORDER_BETA).requestFocus()
                press(name = BETA, key = Key.Spacebar)
                press(name = BETA, key = Key.DirectionDown)
                letters = listOf(DELTA) + letters
                waitForIdle()
                press(name = BETA, key = Key.Escape)
            }

            letters shouldBe listOf(DELTA, ALPHA, BETA, GAMMA)
        }

        test("keep a row within its group") {
            val moves = mutableListOf<String>()
            announcing(content = { Grouped(log = moves::add) }) { announcer ->
                onNodeWithText("First").assertExists()
                onNodeWithText("Second").assertExists()
                onNodeWithContentDescription(REORDER_BETA).requestFocus()
                press(name = BETA, key = Key.Spacebar)
                press(name = BETA, key = Key.DirectionDown)
                press(name = BETA, key = Key.DirectionUp)

                announcer.said() shouldBe listOf(
                    "Beta picked up, position 2 of 2. $KEYS",
                    "Beta moved to position 1 of 2",
                )
            }

            moves shouldBe listOf("Beta Alpha Gamma Delta")
        }
    }

    context("pointer") {
        test("places a row that was picked up where another handle is pressed") {
            val moves = mutableListOf<String>()
            announcing(content = { Letters(log = moves::add) }) { announcer ->
                onNodeWithContentDescription(REORDER_ALPHA).performClick()
                onNodeWithContentDescription("Reorder Gamma").performClick()
                waitForIdle()
                onNodeWithContentDescription(REORDER_ALPHA).assertIsNotSelected()

                announcer.said().last() shouldBe "Alpha dropped at position 3 of 3"
            }

            moves shouldBe listOf("Beta Gamma Alpha")
        }

        test("moves a row that is dragged by its handle past the row below") {
            val moves = mutableListOf<String>()
            announcing(content = { Letters(log = moves::add) }) { announcer ->
                val handle = onNodeWithContentDescription(REORDER_ALPHA)
                handle.performTouchInput { down(center) }
                repeat(DRAG_STEPS) {
                    handle.performTouchInput { moveBy(Offset(x = 0f, y = DRAG_STEP)) }
                    waitForIdle()
                }
                handle.assertIsSelected()
                handle.performTouchInput { up() }
                waitForIdle()
                handle.assertIsNotSelected()
                (topOf(BETA) < topOf(ALPHA)) shouldBe true
                (topOf(ALPHA) < topOf(GAMMA)) shouldBe true

                announcer.said() shouldBe listOf(
                    "Alpha picked up, position 1 of 3. $KEYS",
                    "Alpha moved to position 2 of 3",
                    "Alpha dropped at position 2 of 3",
                )
            }

            moves shouldBe listOf(BETA_FIRST)
        }

        test("leaves a disabled list alone") {
            val moves = mutableListOf<String>()
            announcing(content = { Letters(log = moves::add, enabled = false) }) { announcer ->
                onNodeWithContentDescription(REORDER_ALPHA).assertIsNotEnabled()
                onNodeWithContentDescription(REORDER_ALPHA).performClick()

                announcer.said() shouldBe emptyList()
            }

            moves shouldBe emptyList()
        }
    }

    context("look") {
        test("stacks the rows by the style and shows the handle that replaces the grip") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SortableList(
                            onMove = { _, _ -> },
                            style = sortableListStyle().copy(rowHeight = 60.dp, gap = 10.dp),
                            handle = { Box(modifier = Modifier.size(8.dp).testTag(GRIP)) },
                        ) {
                            item(key = ALPHA, label = ALPHA) { Text(text = ALPHA) }
                            item(key = BETA, label = BETA) { Text(text = BETA) }
                        }
                    }
                }

                topOf(BETA) - topOf(ALPHA) shouldBe 70.dp
                countOf(GRIP).shouldBe(expected = 2)
            }
        }

        test("glides a moved row to its place, and jumps where motion is reduced") {
            runComposeUiTest {
                setContent { Themed { Letters(log = {}) } }

                val start = topOf(BETA)
                onNodeWithContentDescription(REORDER_BETA).requestFocus()
                press(name = BETA, key = Key.Spacebar)
                mainClock.autoAdvance = false
                onNodeWithContentDescription(REORDER_BETA).performKeyInput { pressKey(Key.DirectionDown) }
                mainClock.advanceTimeByFrame()
                mainClock.advanceTimeByFrame()
                mainClock.advanceTimeByFrame()
                val gliding = topOf(BETA)
                mainClock.autoAdvance = true
                waitForIdle()
                val end = topOf(BETA)

                (gliding > start && gliding < end) shouldBe true
            }
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Letters(log = {}) } }

                val start = topOf(GAMMA)
                onNodeWithContentDescription(REORDER_BETA).requestFocus()
                press(name = BETA, key = Key.Spacebar)
                mainClock.autoAdvance = false
                onNodeWithContentDescription(REORDER_BETA).performKeyInput { pressKey(Key.DirectionDown) }
                mainClock.advanceTimeByFrame()
                mainClock.advanceTimeByFrame()

                topOf(BETA) shouldBe start
            }
        }
    }
})
