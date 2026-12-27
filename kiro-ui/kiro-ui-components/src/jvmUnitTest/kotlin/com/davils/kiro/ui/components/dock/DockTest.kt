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

package com.davils.kiro.ui.components.dock

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MAIL: String = "Mail"
private const val NOTES: String = "Notes"
private const val PHOTOS: String = "Photos"
private const val TRASH: String = "Trash"
private const val DOT: String = "dot"
private const val FAR: Float = 500f
private const val OVER_FIRST: Float = 20f
private const val REACH_ITEMS: Int = 3

@Composable
private fun Apps(onOpen: (String) -> Unit) {
    Dock {
        item(label = MAIL, onClick = { onOpen(MAIL) }, isActive = true) {}
        item(label = NOTES, onClick = { onOpen(NOTES) }, enabled = false) {}
        item(label = PHOTOS, onClick = { onOpen(PHOTOS) }) {}
        separator()
        item(label = TRASH, onClick = { onOpen(TRASH) }) {}
    }
}

@Composable
private fun Measured() {
    val plain = dockStyle().copy(
        padding = 0.dp,
        gap = 10.dp,
        shape = RectangleShape,
        containerColor = Color.Blue,
        border = Border(width = 0.dp, color = Color.Transparent),
        itemSize = 40.dp,
        itemShape = RectangleShape,
        itemColors = StateValue(default = Color.Red),
        magnification = 2f,
        reach = 100.dp,
        curve = LinearEasing,
        sizeAnimation = snap(),
        indicatorSize = 4.dp,
        indicatorGap = 6.dp,
    )
    Box(modifier = Modifier.padding(100.dp)) {
        Dock(modifier = Modifier.testTag(TAG), style = plain) {
            item(label = MAIL, onClick = {}) {}
            item(label = NOTES, onClick = {}) {}
            item(label = PHOTOS, onClick = {}) {}
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class DockTest : FunSpec({
    val light = Theme.light()
    val styles = DockStyles.Default

    context("styles") {
        test("take the size of an item from the large control size and reach three items far") {
            val style = styles.resolve(light)
            val control = light.sizes.lg

            style.itemSize shouldBe control.height
            style.reach shouldBe control.height * REACH_ITEMS
            style.magnification.shouldBe(expected = 1.5f)
            style.curve shouldBe light.motion.easings.standard
            style.containerColor shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.itemColors.default shouldBe light.colors.fill.soft
            style.indicatorColor shouldBe light.colors.content.default
        }

        test("change the size of an item at once while the motion is reduced") {
            styles.resolve(reducedMotion).sizeAnimation shouldBe snap()
        }
    }

    context("dock") {
        test("names every item, marks the active ones and reports a click") {
            val opened = runLoggingComposeUiTest<String> { log ->
                setContent { Themed(theme = reducedMotion) { Apps(onOpen = log) } }

                onNodeWithContentDescription(MAIL).assertIsSelected()
                val resting = onNodeWithContentDescription(PHOTOS).fetchSemanticsNode().config
                (SemanticsProperties.Selected in resting) shouldBe false
                onNodeWithContentDescription(NOTES).assertIsNotEnabled()
                onNodeWithContentDescription(PHOTOS).performClick()
                onNodeWithContentDescription(NOTES).performClick()
            }

            opened shouldBe listOf(PHOTOS)
        }

        test("moves the focus with the arrow keys without opening, past a disabled item and a separator") {
            val opened = runLoggingComposeUiTest<String> { log ->
                setContent { Themed(theme = reducedMotion) { Apps(onOpen = log) } }

                onNodeWithContentDescription(MAIL).requestFocus()
                onNodeWithContentDescription(MAIL).performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithContentDescription(PHOTOS).assertIsFocused()
                onNodeWithContentDescription(PHOTOS).performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithContentDescription(TRASH).assertIsFocused()
                onNodeWithContentDescription(TRASH).performKeyInput { pressKey(Key.MoveHome) }
                onNodeWithContentDescription(MAIL).assertIsFocused()
                onNodeWithContentDescription(MAIL).performKeyInput { pressKey(Key.MoveEnd) }
                onNodeWithContentDescription(TRASH).performKeyInput { pressKey(Key.Enter) }
            }

            opened shouldBe listOf(TRASH)
        }

        test("takes the focus once, on the item that had it last") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Apps(onOpen = {}) } }

                onNodeWithContentDescription(PHOTOS).requestFocus()
                onNodeWithContentDescription(PHOTOS).assertIsNotFocused()
                onNodeWithContentDescription(MAIL).requestFocus()
                onNodeWithContentDescription(MAIL).performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithContentDescription(MAIL).requestFocus()
                onNodeWithContentDescription(MAIL).assertIsNotFocused()
                onNodeWithContentDescription(PHOTOS).assertIsFocused()
            }
        }

        test("shows the label of an item while the pointer is over it") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) { Box(modifier = Modifier.padding(80.dp)) { Apps(onOpen = {}) } }
                }

                onNodeWithText(PHOTOS).assertDoesNotExist()
                onNodeWithContentDescription(PHOTOS).performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText(PHOTOS).assertExists()
            }
        }

        test("grows the items by their distance to the pointer and lets them rest when it leaves") {
            runComposeUiTest {
                setContent { Themed { Measured() } }

                onNodeWithContentDescription(MAIL).assertWidthIsEqualTo(40.dp)
                onNodeWithTag(TAG).performMouseInput { moveTo(Offset(x = OVER_FIRST, y = OVER_FIRST)) }
                waitForIdle()
                onNodeWithContentDescription(MAIL).assertWidthIsEqualTo(80.dp)
                onNodeWithContentDescription(NOTES).assertWidthIsEqualTo(60.dp)
                onNodeWithContentDescription(PHOTOS).assertWidthIsEqualTo(40.dp)
                onNodeWithTag(TAG).assertWidthIsEqualTo(140.dp)
                onNodeWithTag(TAG).performMouseInput { moveTo(Offset(x = -FAR, y = -FAR)) }
                waitForIdle()
                onNodeWithContentDescription(MAIL).assertWidthIsEqualTo(40.dp)
                onNodeWithContentDescription(NOTES).assertWidthIsEqualTo(40.dp)
            }
        }

        test("lets the items rest when a finger is lifted") {
            runComposeUiTest {
                setContent { Themed { Measured() } }

                onNodeWithTag(TAG).performTouchInput { down(Offset(x = OVER_FIRST, y = OVER_FIRST)) }
                waitForIdle()
                onNodeWithContentDescription(MAIL).assertWidthIsEqualTo(80.dp)
                onNodeWithTag(TAG).performTouchInput { up() }
                waitForIdle()
                onNodeWithContentDescription(MAIL).assertWidthIsEqualTo(40.dp)
            }
        }

        test("lets nothing grow while the motion is reduced") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Measured() } }

                onNodeWithTag(TAG).performMouseInput { moveTo(Offset(x = OVER_FIRST, y = OVER_FIRST)) }
                waitForIdle()
                onNodeWithContentDescription(MAIL).assertWidthIsEqualTo(40.dp)
                onNodeWithContentDescription(NOTES).assertWidthIsEqualTo(40.dp)
            }
        }

        test("draws a changed style: shelf, items and sizes") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Measured() } }

                val node = onNodeWithTag(TAG)
                node.assertHeightIsEqualTo(50.dp)
                val pixels = node.captureToImage().toPixelMap()
                pixels[OVER_FIRST.toInt(), OVER_FIRST.toInt()] shouldBe Color.Red
                pixels[pixels.width / 2 - OVER_FIRST.toInt() - 1, OVER_FIRST.toInt()] shouldBe Color.Blue
                pixels[OVER_FIRST.toInt(), pixels.height - 2] shouldBe Color.Blue
            }
        }

        test("shows the dot it is given below every active item") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Dock(indicator = { Box(modifier = Modifier.size(4.dp).testTag(DOT)) }) {
                            item(label = MAIL, onClick = {}, isActive = true) {}
                            item(label = NOTES, onClick = {}) {}
                            item(label = PHOTOS, onClick = {}, isActive = true) {}
                        }
                    }
                }

                val dots = onAllNodesWithTag(DOT).fetchSemanticsNodes()
                dots.size shouldBe 2
                val dot = dots.first().boundsInRoot
                val item = onNodeWithContentDescription(MAIL).fetchSemanticsNode().boundsInRoot
                (dot.top >= item.bottom) shouldBe true
            }
        }
    }
})
