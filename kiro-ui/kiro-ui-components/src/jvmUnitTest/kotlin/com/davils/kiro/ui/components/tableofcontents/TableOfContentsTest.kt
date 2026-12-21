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

package com.davils.kiro.ui.components.tableofcontents

import androidx.compose.animation.core.snap
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val INTRO: String = "Introduction"
private const val INSTALL: String = "Installation"
private const val GRADLE: String = "Gradle"
private const val USAGE: String = "Usage"
private const val PAGE: String = "page"
private const val SECTION: Int = 400
private const val THIRD: Int = 800
private const val STEP: Float = 50f
private const val EDGE: Int = 1
private const val FIRST_ROW: Int = 15
private const val SECOND_ROW: Int = 45
private val Headings: List<String> = listOf(INTRO, INSTALL, USAGE)

@Composable
private fun Outline(state: TableOfContentsState<String>, onJump: (String) -> Unit = {}) {
    TableOfContents(state = state, onJump = onJump) {
        entry(key = INTRO) { Text(INTRO) }
        entry(key = INSTALL) { Text(INSTALL) }
        entry(key = GRADLE, level = 2) { Text(GRADLE) }
        entry(key = USAGE) { Text(USAGE) }
    }
}

@Composable
private fun Manual(scroll: ScrollState) {
    val state = rememberTableOfContentsState<String>(scroll = rememberTableOfContentsScroll(state = scroll))
    Row {
        val page = Modifier
            .width(200.dp)
            .height(300.dp)
            .testTag(PAGE)
            .verticalScroll(scroll)
        Column(modifier = page) {
            Headings.forEach { heading ->
                Box(modifier = Modifier.height(SECTION.dp).tableOfContentsSection(state = state, key = heading))
            }
        }
        TableOfContents(state = state) {
            Headings.forEach { heading -> entry(key = heading) { Text(heading) } }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class TableOfContentsTest : FunSpec({
    val light = Theme.light()
    val styles = TableOfContentsStyles.Default

    context("styles") {
        test("keep the entries quiet, the one in view strong, and mark it in the accent color") {
            val style = styles.resolve(light)

            style.content.default shouldBe light.colors.content.subtle
            style.content.selected shouldBe light.colors.content.strong
            style.titleColor shouldBe light.colors.content.strong
            style.trackColor shouldBe light.colors.stroke.default
            style.trackThickness shouldBe light.borders.thin
            style.indicatorColor shouldBe light.colors.accent.solid
            style.indicatorThickness shouldBe light.borders.thick
            style.entryHeight shouldBe light.sizes.sm.height
        }

        test("let the indicator jump while the motion is reduced") {
            val style = styles.resolve(reducedMotion)

            style.indicatorLeading shouldBe snap()
            style.indicatorTrailing shouldBe snap()
        }
    }

    context("table of contents") {
        test("marks the entry of the section in view and shows its title") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Outline(state = remember { TableOfContentsState(initialActive = INSTALL) })
                    }
                }

                onNodeWithText("On this page").assertExists()
                onNodeWithText(INSTALL).assertIsSelected()
                onNodeWithText(INTRO).assertIsNotSelected()
            }
        }

        test("takes its title from the language, another one from its caller, or none") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion.copy(formats = formatsOf("de"))) {
                        Column {
                            Outline(state = remember { TableOfContentsState() })
                            TableOfContents(state = remember { TableOfContentsState<String>() }, title = "Contents") {}
                            TableOfContents(state = remember { TableOfContentsState<String>() }, title = null) {}
                        }
                    }
                }

                onNodeWithText("Auf dieser Seite").assertExists()
                onNodeWithText("Contents").assertExists()
                onNodeWithText("On this page").assertDoesNotExist()
            }
        }

        test("follows an entry on a click, which makes its section the one in view") {
            val state = TableOfContentsState(initialActive = INTRO)
            val followed = runLoggingComposeUiTest<String> { log ->
                setContent { Themed(theme = reducedMotion) { Outline(state = state, onJump = log) } }

                onNodeWithText(USAGE).performClick()
                waitForIdle()
                onNodeWithText(USAGE).assertIsSelected()
                onNodeWithText(INTRO).assertIsNotSelected()
            }

            followed shouldBe listOf(USAGE)
            state.active shouldBe USAGE
        }

        test("moves the focus with the arrow keys and follows an entry with Enter") {
            val followed = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        Outline(state = remember { TableOfContentsState(initialActive = INTRO) }, onJump = log)
                    }
                }

                onNodeWithText(INTRO).requestFocus()
                onNodeWithText(INTRO).performKeyInput { pressKey(Key.DirectionDown) }
                onNodeWithText(INSTALL).assertIsFocused()
                onNodeWithText(INSTALL).performKeyInput { pressKey(Key.MoveEnd) }
                onNodeWithText(USAGE).assertIsFocused()
                onNodeWithText(USAGE).performKeyInput { pressKey(Key.DirectionUp) }
                onNodeWithText(GRADLE).assertIsFocused()
                onNodeWithText(GRADLE).performKeyInput { pressKey(Key.Enter) }
                onNodeWithText(GRADLE).assertIsSelected()
            }

            followed shouldBe listOf(GRADLE)
        }

        test("takes the focus once, on the entry of the section in view") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Outline(state = remember { TableOfContentsState(initialActive = INSTALL) })
                    }
                }

                onNodeWithText(INTRO).requestFocus()
                onNodeWithText(INTRO).assertIsNotFocused()
                onNodeWithText(INSTALL).requestFocus()
                onNodeWithText(INSTALL).assertIsFocused()
            }
        }

        test("moves an entry in by the indent of the style for every level below the first") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        TableOfContents(
                            state = remember { TableOfContentsState<String>() },
                            style = tableOfContentsStyle().copy(indent = 24.dp),
                        ) {
                            entry(key = INSTALL) { Text(INSTALL) }
                            entry(key = GRADLE, level = 2) { Text(GRADLE) }
                            entry(key = USAGE, level = 3) { Text(USAGE) }
                        }
                    }
                }

                val first = onNodeWithText(INSTALL, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
                val second = onNodeWithText(GRADLE, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
                val third = onNodeWithText(USAGE, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
                (second - first).shouldBe(expected = 24f)
                (third - first).shouldBe(expected = 48f)
            }
        }

        test("scrolls the page to the section of a followed entry and follows the page as it scrolls") {
            val scroll = ScrollState(initial = 0)
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Manual(scroll = scroll) } }

                onNodeWithText(INTRO).assertIsSelected()
                onNodeWithText(INSTALL).performClick()
                waitForIdle()
                scroll.value shouldBe SECTION
                onNodeWithText(INSTALL).assertIsSelected()
                runOnIdle { val _ = scroll.dispatchRawDelta(delta = STEP) }
                onNodeWithText(INSTALL).assertIsSelected()
                runOnIdle { val _ = scroll.dispatchRawDelta(delta = -STEP - STEP) }
                onNodeWithText(INTRO).assertIsSelected()
                runOnIdle { val _ = scroll.dispatchRawDelta(delta = STEP) }
                onNodeWithText(INSTALL).assertIsSelected()
                onNodeWithText(USAGE).performClick()
                waitForIdle()
                scroll.value shouldBe THIRD
                onNodeWithText(USAGE).assertIsSelected()
            }
        }

        test("draws a changed style: the track along the start edge and the indicator beside the entry in view") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = tableOfContentsStyle().copy(
                            entryHeight = 30.dp,
                            trackColor = Color.Blue,
                            trackThickness = 4.dp,
                            indicatorColor = Color.Red,
                            indicatorThickness = 4.dp,
                            indicatorShape = RectangleShape,
                        )
                        TableOfContents(
                            state = remember { TableOfContentsState(initialActive = USAGE) },
                            modifier = Modifier.testTag(TAG),
                            title = null,
                            style = changed,
                        ) {
                            entry(key = INTRO) { Text(INTRO) }
                            entry(key = USAGE) { Text(USAGE) }
                        }
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[EDGE, FIRST_ROW] shouldBe Color.Blue
                pixels[EDGE, SECOND_ROW] shouldBe Color.Red
            }
        }
    }
})
