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

package com.davils.kiro.ui.components.toggletooltip

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LABEL: String = "About billing cycles"
private const val NOTE: String = "You are billed on the first day of each month."
private const val LINK: String = "See the plans"
private const val MORE: String = "More information"
private const val OUTSIDE: String = "Outside"

private val expands: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)
private val collapses: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)
private val note: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle)

@OptIn(ExperimentalTestApi::class)
class ToggleTooltipTest : FunSpec({
    context("styles") {
        test("derive the note and the button from the tokens of the theme") {
            val light = Theme.light()
            val style = ToggleTooltipStyles.Default.resolve(light)

            style.panel.container shouldBe light.colors.surface.overlay
            style.panel.padding shouldBe 12.dp
            style.panel.shadow shouldBe light.shadows.md
            style.maxWidth shouldBe 288.dp
            style.gap shouldBe 8.dp
            style.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.trigger shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Ghost, ButtonSize.IconSm)
            style.icon shouldBe Lucide.Info
            style.label shouldBe MORE
        }
    }

    context("state") {
        test("starts closed, toggles, closes and describes itself") {
            val state = ToggleTooltipState()

            state.isOpen shouldBe false
            state.toggle()
            state.isOpen shouldBe true
            state.toString() shouldBe "ToggleTooltipState(isOpen=true)"
            state.close()
            state.isOpen shouldBe false
            ToggleTooltipState(isInitiallyOpen = true).isOpen shouldBe true
        }
    }

    context("toggle tooltip") {
        test("opens on a click and not on hover, says whether it is open and closes on another click") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(modifier = Modifier.padding(120.dp)) { ToggleTooltip(label = LABEL) { Text(NOTE) } }
                    }
                }

                val trigger = onNode(hasContentDescription(LABEL) and hasClickAction())
                trigger.performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText(NOTE).assertDoesNotExist()
                trigger.assert(expands)
                trigger.performClick()
                waitForIdle()
                onNodeWithText(NOTE).assertExists()
                trigger.assert(collapses)
                findings() shouldBe emptyList()
                trigger.performClick()
                waitForIdle()
                onNodeWithText(NOTE).assertDoesNotExist()
            }
        }

        test("opens with the keyboard, moves the focus into the note and returns it on escape") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(modifier = Modifier.padding(120.dp)) {
                            ToggleTooltip(label = LABEL) {
                                Text(NOTE)
                                Button(onClick = {}, variant = ButtonVariant.Link) { Text(LINK) }
                            }
                        }
                    }
                }

                val trigger = onNode(hasContentDescription(LABEL) and hasClickAction())
                trigger.requestFocus()
                trigger.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                onNodeWithText(NOTE).assertExists()
                onNode(note and isFocused()).performKeyInput { pressKey(Key.Tab) }
                waitForIdle()
                onNodeWithText(LINK).assertIsFocused()
                onNodeWithText(LINK).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                onNodeWithText(NOTE).assertDoesNotExist()
                trigger.assertIsFocused()
            }
        }

        test("does not trap the focus: the tab key leaves the note, which closes it") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(modifier = Modifier.padding(120.dp)) {
                            ToggleTooltip(label = LABEL, state = rememberToggleTooltipState(isInitiallyOpen = true)) {
                                Button(onClick = {}, variant = ButtonVariant.Link) { Text(LINK) }
                            }
                        }
                    }
                }

                waitForIdle()
                onNode(note and isFocused()).performKeyInput { pressKey(Key.Tab) }
                waitForIdle()
                onNodeWithText(LINK).assertIsFocused()
                onNodeWithText(LINK).performKeyInput { pressKey(Key.Tab) }
                waitForIdle()
                onNodeWithText(LINK).assertDoesNotExist()
            }
        }

        test("closes when something outside of the note is clicked") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(modifier = Modifier.padding(120.dp)) {
                            Text(OUTSIDE)
                            ToggleTooltip(state = rememberToggleTooltipState(isInitiallyOpen = true)) { Text(NOTE) }
                        }
                    }
                }

                onNodeWithText(NOTE).assertExists()
                onNode(hasContentDescription(MORE) and hasClickAction()).assertExists()
                onNodeWithText(OUTSIDE).performClick()
                waitForIdle()
                onNodeWithText(NOTE).assertDoesNotExist()
            }
        }

        test("shows a changed style: the color and the width of the note and the name of the button") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val style = toggleTooltipStyle()
                        val changed = style.copy(
                            panel = style.panel.copy(container = Color.Red),
                            maxWidth = 60.dp,
                            label = "Details",
                        )
                        Box(modifier = Modifier.padding(120.dp)) {
                            ToggleTooltip(
                                state = rememberToggleTooltipState(isInitiallyOpen = true),
                                style = changed,
                            ) { Text(NOTE) }
                        }
                    }
                }

                val panel = onNode(note)
                val pixels = panel.captureToImage().toPixelMap()

                panel.assertWidthIsEqualTo(60.dp)
                pixels[pixels.width / 2, 2] shouldBe Color.Red
                onNode(hasContentDescription("Details") and hasClickAction()).assertExists()
            }
        }

        test("takes another content of its button") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Box(modifier = Modifier.padding(120.dp)) {
                            ToggleTooltip(label = "Why?", trigger = { Text("Why?") }) { Text(NOTE) }
                        }
                    }
                }

                onNodeWithText("Why?").performClick()
                waitForIdle()
                onNodeWithText(NOTE).assertExists()
            }
        }
    }
})
