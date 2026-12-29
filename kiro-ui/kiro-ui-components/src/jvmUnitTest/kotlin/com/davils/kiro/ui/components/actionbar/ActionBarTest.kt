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

package com.davils.kiro.ui.components.actionbar

import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val NAME: String = "Selection actions"
private const val CLOSE: String = "Clear selection"
private const val ARCHIVE: String = "Archive"
private const val MOVE: String = "Move"
private const val DELETE: String = "Delete"
private const val OUTSIDE: String = "Outside"
private const val OWN: String = "Done"
private const val SELECTED: String = "Selected: 3"
private const val COUNT: Int = 3
private const val NEAR_EDGE: Int = 3
private const val FRAME: Long = 16L
private val NARROW: Dp = 200.dp

@Composable
private fun Bar(open: Boolean, count: Int = COUNT, side: Side = Side.Bottom, onClose: () -> Unit = {}) {
    ActionBar(open = open, onClose = onClose, modifier = Modifier.testTag(TAG), side = side) {
        selection(count = count)
        separator()
        action { Button(onClick = {}) { Text(ARCHIVE) } }
        action(enabled = false) { Button(onClick = {}, enabled = false) { Text(MOVE) } }
        action { Button(onClick = {}) { Text(DELETE) } }
        close()
    }
}

@OptIn(ExperimentalTestApi::class)
class ActionBarTest : FunSpec({
    val light = Theme.light()
    val styles = ActionBarStyles.Default

    context("styles") {
        test("lie on the overlay surface with a hairline and take their motion from the overlay tokens") {
            val style = styles.resolve(light)

            style.containerColor shouldBe light.colors.surface.overlay
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.shadow shouldBe light.shadows.md
            style.selectionColor shouldBe light.colors.content.strong
            style.separatorColor shouldBe light.colors.stroke.default
            style.slideDistance shouldBe light.motion.overlay.slideDistance
        }

        test("neither slide nor fade while the motion is reduced") {
            val style = styles.resolve(reducedMotion)

            style.enterAnimation shouldBe snap()
            style.exitAnimation shouldBe snap()
        }

        test("take their texts from the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(light.copy(formats = formatsOf("de")))

            english.label shouldBe NAME
            english.closeLabel shouldBe CLOSE
            english.selection(COUNT) shouldBe SELECTED
            german.selection(COUNT) shouldBe "Ausgewählt: 3"
            german.closeLabel shouldBe "Auswahl aufheben"
        }
    }

    context("action bar") {
        test("is not there while it is closed and leaves again when it closes") {
            var isOpen by mutableStateOf(false)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Bar(open = isOpen) } }

                onNodeWithTag(TAG).assertDoesNotExist()
                isOpen = true
                waitForIdle()
                onNodeWithTag(TAG).assertExists()
                onNodeWithText(SELECTED).assertExists()
                isOpen = false
                waitForIdle()
                onNodeWithTag(TAG).assertDoesNotExist()
            }
        }

        test("says its name and what is selected when it appears, and the selection when it changes") {
            var isOpen by mutableStateOf(false)
            var count by mutableIntStateOf(value = COUNT)
            announcing(content = { Bar(open = isOpen, count = count) }) { announcer ->
                announcer.announcements shouldBe emptyList()
                isOpen = true
                waitForIdle()
                announcer.announcements shouldContain (NAME to Urgency.Polite)
                announcer.announcements shouldContain (SELECTED to Urgency.Polite)
                count = COUNT + 1
                waitForIdle()
                announcer.announcements.last() shouldBe ("Selected: 4" to Urgency.Polite)
                onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, NAME)).assertExists()
                findings() shouldBe emptyList()
            }
        }

        test("goes on in the next line where its container is too narrow") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Box(Modifier.width(NARROW)) { Bar(open = true) } } }

                val bar = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                val first = onNodeWithText(SELECTED).getUnclippedBoundsInRoot()
                val last = onNodeWithText(DELETE).getUnclippedBoundsInRoot()
                (last.top > first.bottom) shouldBe true
                (last.right <= bar.right) shouldBe true
                (last.bottom <= bar.bottom) shouldBe true
            }
        }

        test("leaves the focus where it is when it opens") {
            var isOpen by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Column {
                            Button(onClick = {}) { Text(OUTSIDE) }
                            Bar(open = isOpen)
                        }
                    }
                }

                onNodeWithText(OUTSIDE).requestFocus()
                isOpen = true
                waitForIdle()
                onNodeWithText(OUTSIDE).assertIsFocused()
                onNodeWithText(ARCHIVE).assertIsNotFocused()
            }
        }

        test("moves the focus between its actions with the arrow keys, past a disabled one") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Bar(open = true) } }

                onNodeWithText(ARCHIVE).requestFocus()
                onNodeWithText(ARCHIVE).performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithText(DELETE).assertIsFocused()
                onNodeWithText(DELETE).performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithContentDescription(CLOSE).assertIsFocused()
                onNodeWithContentDescription(CLOSE).performKeyInput { pressKey(Key.MoveHome) }
                onNodeWithText(ARCHIVE).assertIsFocused()
                onNodeWithText(ARCHIVE).performKeyInput { pressKey(Key.DirectionLeft) }
                onNodeWithContentDescription(CLOSE).assertIsFocused()
            }
        }

        test("goes on with the arrow keys from the action that was clicked") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Bar(open = true) } }

                onNodeWithText(DELETE).performMouseInput { click() }
                onNodeWithText(DELETE).assertIsFocused()
                onNodeWithText(DELETE).performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithContentDescription(CLOSE).assertIsFocused()
                onNodeWithText(DELETE).requestFocus()
                onNodeWithText(DELETE).assertIsNotFocused()
            }
        }

        test("takes the focus once, on the first action") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Bar(open = true) } }

                onNodeWithText(DELETE).requestFocus()
                onNodeWithText(DELETE).assertIsNotFocused()
                onNodeWithText(ARCHIVE).requestFocus()
                onNodeWithText(ARCHIVE).assertIsFocused()
            }
        }

        test("closes with Escape while the focus is inside, and with its close button") {
            val closed = runCountingComposeUiTest { count ->
                setContent { Themed(theme = reducedMotion) { Bar(open = true, onClose = count) } }

                onNodeWithText(ARCHIVE).requestFocus()
                onNodeWithText(ARCHIVE).performKeyInput { pressKey(Key.Escape) }
                onNodeWithContentDescription(CLOSE).performClick()
            }

            closed shouldBe 2
        }

        test("shows the close button it is given, which closes it as well") {
            val closed = runCountingComposeUiTest { count ->
                setContent {
                    Themed(theme = reducedMotion) {
                        ActionBar(open = true, onClose = count) {
                            selection(count = 1)
                            content { Text("of 40") }
                            close { onClose -> Button(onClick = onClose) { Text(OWN) } }
                        }
                    }
                }

                onNodeWithText("of 40").assertExists()
                onNodeWithContentDescription(CLOSE).assertDoesNotExist()
                onNodeWithText(OWN).performClick()
            }

            closed shouldBe 1
        }

        test("draws a changed style: surface and height") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = actionBarStyle().copy(
                            height = 60.dp,
                            shape = RectangleShape,
                            containerColor = Color.Blue,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            selection = { count -> "$count rows" },
                        )
                        ActionBar(open = true, onClose = {}, modifier = Modifier.testTag(TAG), style = changed) {
                            selection(count = 2)
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertHeightIsEqualTo(60.dp)
                onNodeWithText("2 rows").assertExists()
                node.captureToImage().toPixelMap()[NEAR_EDGE, NEAR_EDGE] shouldBe Color.Blue
            }
        }

        test("slides in from the side it lies at") {
            var isOpen by mutableStateOf(false)
            Side.entries.forEach { side ->
                isOpen = false
                runComposeUiTest {
                    mainClock.autoAdvance = false
                    setContent { Themed { Bar(open = isOpen, side = side) } }

                    isOpen = true
                    mainClock.advanceTimeBy(milliseconds = FRAME)
                    mainClock.advanceTimeBy(milliseconds = FRAME)
                    val entering = onNodeWithText(ARCHIVE).fetchSemanticsNode().positionInRoot
                    mainClock.autoAdvance = true
                    waitForIdle()
                    val resting = onNodeWithText(ARCHIVE).fetchSemanticsNode().positionInRoot
                    val isFromItsSide = when (side) {
                        Side.Top -> entering.y < resting.y
                        Side.Bottom -> entering.y > resting.y
                        Side.Start -> entering.x < resting.x
                        Side.End -> entering.x > resting.x
                    }
                    isFromItsSide shouldBe true
                }
            }
        }
    }
})
