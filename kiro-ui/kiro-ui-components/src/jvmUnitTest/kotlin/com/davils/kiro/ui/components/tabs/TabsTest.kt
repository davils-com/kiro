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

package com.davils.kiro.ui.components.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.User
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FILL: Float = 0.3f

private const val ACCOUNT: String = "Account"
private const val PASSWORD: String = "Password"

@OptIn(ExperimentalTestApi::class)
class TabsTest : FunSpec({
    val light = Theme.light()
    val dark = Theme.dark()

    context("styles") {
        test("draw a soft list of the medium control size with a raised active trigger") {
            val style = TabsStyles.Default.resolve(light, TabsVariant.Default)
            val control = light.sizes.md

            style.listContainer shouldBe light.colors.fill.soft
            style.listHeight shouldBe control.height
            style.listPadding shouldBe light.spacing(steps = 0.75f)
            style.triggerHeight shouldBe control.height - style.listPadding * 2 - light.borders.thin
            style.triggerGap shouldBe control.gap
            style.iconSize shouldBe control.icon
            style.colors.container.selected shouldBe light.colors.surface.canvas
            style.colors.content.default shouldBe light.colors.content.strong
                .copy(alpha = 0.6f)
            style.activeShadow shouldBe light.shadows.sm
            style.indicator shouldBe null
        }

        test("underline the active trigger of the line variant and raise it with the input color in dark mode") {
            val line = TabsStyles.Default.resolve(dark, TabsVariant.Line)
            val raised = TabsStyles.Default.resolve(dark, TabsVariant.Default)

            line.indicator?.color shouldBe dark.colors.content.strong
            line.indicator?.thickness shouldBe dark.borders.thick
            line.listGap shouldBe dark.spacing(steps = 1f)
            raised.colors.container.selected shouldBe dark.inputTint(FILL)
            raised.colors.border.selected shouldBe dark.colors.stroke.field
            raised.colors.content.default shouldBe dark.colors.content.subtle
        }

        test("follow the density of the theme") {
            val compact = light.copy(sizes = ControlSizes.from(density = ControlDensity.Compact))
            val style = TabsStyles.Default.resolve(compact, TabsVariant.Default)

            style.listHeight shouldBe compact.sizes.md.height
            style.triggerHeight shouldBe compact.sizes.md.height - style.listPadding * 2 - compact.borders.thin
        }

        test("need a style of their own for custom variants") {
            shouldThrow<IllegalArgumentException> { TabsStyles.Default.resolve(light, Unknown) }
        }
    }

    context("tabs") {
        test("shows the content of the selected tab") {
            var selected by mutableStateOf(ACCOUNT)

            runComposeUiTest {
                setContent {
                    Themed {
                        Tabs(
                            selected = selected,
                            onSelectedChange = { selected = it },
                            listModifier = Modifier.testTag(TAG),
                        ) {
                            tab(value = ACCOUNT, content = { Text("Account settings") }) {
                                Icon(icon = Lucide.User, placement = IconPlacement.Leading)
                                Text(ACCOUNT)
                            }
                            tab(value = PASSWORD, content = { Text("Password settings") }) { Text(PASSWORD) }
                        }
                    }
                }

                onNodeWithTag(TAG).assertHeightIsEqualTo(32.dp)
                onNodeWithText("Account settings").assertExists()
                onNodeWithText(PASSWORD).performMouseInput { moveTo(center) }
                onNodeWithText(PASSWORD).performClick()
                onNodeWithText("Password settings").assertExists()
                onNodeWithText(PASSWORD).assertIsSelected()
            }

            selected shouldBe PASSWORD
        }

        test("selects the next enabled tab with the arrow keys") {
            var selected by mutableStateOf(ACCOUNT)

            runComposeUiTest {
                setContent {
                    Themed {
                        Column {
                            Tabs(
                                selected = selected,
                                onSelectedChange = { selected = it },
                                orientation = Orientation.Vertical,
                                variant = TabsVariant.Line,
                            ) {
                                tab(value = ACCOUNT) { Text(ACCOUNT) }
                                tab(value = "Billing", enabled = false) { Text("Billing") }
                                tab(value = PASSWORD) { Text(PASSWORD) }
                            }
                            Tabs(selected = "none", onSelectedChange = {}, variant = TabsVariant.Line) {
                                tab(value = ACCOUNT) { Text("Other") }
                            }
                        }
                    }
                }

                onNodeWithText(ACCOUNT).requestFocus()
                onNodeWithText(ACCOUNT).performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                onNode(isFocused()).performKeyInput { pressKey(Key.A) }
            }

            selected shouldBe PASSWORD
        }
    }

    context("kept content") {
        test("keeps its state while another tab is shown and leaves the semantics and the focus") {
            listOf(true, false).forEach { isKept ->
                var tab by mutableStateOf(ACCOUNT)

                runComposeUiTest {
                    setContent {
                        Themed {
                            Tabs(selected = tab, onSelectedChange = { tab = it }, isContentKept = isKept) {
                                tab(value = ACCOUNT, content = { Counter() }) { Text(ACCOUNT) }
                                tab(value = PASSWORD, content = { Text("Secret") }) { Text(PASSWORD) }
                            }
                        }
                    }

                    onNodeWithText("Count 0").performClick()
                    onNodeWithText("Count 1").requestFocus()
                    tab = PASSWORD
                    waitForIdle()
                    onNodeWithText("Secret").assertIsDisplayed()
                    onNodeWithText("Count 1").assertDoesNotExist()
                    onRoot().performKeyInput { pressKey(Key.Enter) }
                    waitForIdle()
                    tab = ACCOUNT
                    waitForIdle()
                    val count = 1.takeIf { isKept } ?: 0
                    onNodeWithText("Count $count").assertIsDisplayed()
                }
            }
        }
    }
})

@Composable
private fun Counter() {
    var count by remember { mutableStateOf(0) }
    Button(onClick = { count++ }) { Text("Count $count") }
}
