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

package com.davils.kiro.ui.components.popover

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.primitive.overlay.Placement
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.primitive.overlay.popoverPanel
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val OPEN: String = "Open"
private const val TITLE: String = "Dimensions"

@OptIn(ExperimentalTestApi::class)
class PopoverTest : FunSpec({
    context("styles") {
        test("are popover panels of 72 steps with a gap of two and a half steps") {
            val light = Theme.light()
            val style = PopoverStyles.Default.resolve(light)

            style.width shouldBe light.spacing(steps = 72f)
            style.gap shouldBe light.spacing(steps = 2.5f)
            style.panel shouldBe light.popoverPanel()
            style.panel.container shouldBe light.colors.surface.overlay
            style.panel.shadow shouldBe light.shadows.md
        }
    }

    context("popover") {
        test("opens from its trigger and closes with escape") {
            var isOpen by mutableStateOf(false)

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Popover(
                            expanded = isOpen,
                            onExpandedChange = { isOpen = it },
                            trigger = { Button(onClick = { isOpen = true }) { Text(OPEN) } },
                            placement = Placement(side = Side.End),
                        ) {
                            PopoverHeader {
                                PopoverTitle(text = TITLE)
                                PopoverDescription(text = "Set the dimensions.")
                            }
                        }
                    }
                }

                onNodeWithText(OPEN).performClick()
                waitForIdle()
                onNodeWithText(TITLE).assertExists()
                onNode(isFocused() and !hasClickAction()).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                onNodeWithText(TITLE).assertDoesNotExist()
            }

            isOpen shouldBe false
        }

        test("animates its content in and out") {
            runComposeUiTest {
                setContent {
                    Themed {
                        var isShown by remember { mutableStateOf(true) }
                        Popover(expanded = isShown, onExpandedChange = { isShown = it }, trigger = { Text(OPEN) }) {
                            Button(onClick = { isShown = false }) { Text(TITLE) }
                        }
                    }
                }

                onNodeWithText(TITLE).performClick()
                waitForIdle()
                onNodeWithText(TITLE).assertDoesNotExist()
            }
        }
    }

    context("width") {
        test("comes from the caller") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Popover(expanded = true, onExpandedChange = {}, trigger = { Text(OPEN) }, width = 400.dp) {
                            Box(modifier = Modifier.fillMaxWidth().testTag(TITLE))
                        }
                    }
                }

                val inset = Theme.light().popoverPanel().padding * 2
                onNodeWithTag(TITLE).assertWidthIsEqualTo(400.dp - inset)
            }
        }
    }
})
