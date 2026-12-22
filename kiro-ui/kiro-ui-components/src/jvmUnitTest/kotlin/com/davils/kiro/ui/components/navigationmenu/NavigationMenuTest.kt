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

package com.davils.kiro.ui.components.navigationmenu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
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
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val GETTING_STARTED: String = "Getting started"
private const val COMPONENTS: String = "Components"
private const val INTRODUCTION: String = "Introduction"
private const val ALERT: String = "Alert Dialog"
private const val WAIT_MILLIS: Long = 400
private const val PRODUCTS: String = "Products"
private const val SWITCHING: String = "Switching"
private const val CAMPUS: String = "Campus"
private const val ACCESS: String = "Access layer"

@OptIn(ExperimentalTestApi::class)
class NavigationMenuTest : FunSpec({
    context("styles") {
        test("take the large control size for the triggers and the smallest icon size for the chevron") {
            val light = Theme.light()
            val style = NavigationMenuStyles.Default.resolve(light)

            style.triggerHeight shouldBe light.sizes.lg.height
            style.triggerHorizontalPadding shouldBe light.sizes.lg.padding
            style.chevronSize shouldBe light.sizes.xs.icon
            style.hover shouldBe light.colors.fill.soft
        }

        test("follow the density of the theme") {
            val light = Theme.light()
            val compact = light.copy(sizes = ControlSizes.from(density = ControlDensity.Compact))

            NavigationMenuStyles.Default.resolve(compact).triggerHeight shouldBe compact.sizes.lg.height
        }
    }

    context("navigation menu") {
        test("opens a panel on hover and follows the pointer to the next trigger") {
            val visited = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed(theme = reducedMotion) {
                        NavigationMenu {
                            item(label = GETTING_STARTED) {
                                NavigationMenuLink(
                                    onClick = { record(INTRODUCTION) },
                                    isActive = true,
                                ) { Text(INTRODUCTION) }
                            }
                            item(label = COMPONENTS) {
                                NavigationMenuLink(onClick = { record(ALERT) }) { Text(ALERT) }
                            }
                            link(label = "Docs", onClick = { record("Docs") })
                        }
                    }
                }

                onNodeWithText(GETTING_STARTED).performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(WAIT_MILLIS)
                waitForIdle()
                onNodeWithText(INTRODUCTION).assertExists()
                onNodeWithText(COMPONENTS).performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(WAIT_MILLIS)
                waitForIdle()
                onNodeWithText(ALERT).performMouseInput { moveTo(center) }
                onNodeWithText(ALERT).performClick()
                onNodeWithText("Docs").performClick()
            }

            visited shouldBe "Docs"
        }

        test("toggles with clicks and moves with the arrow keys") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        NavigationMenu {
                            item(label = GETTING_STARTED) { Text(INTRODUCTION) }
                            item(label = COMPONENTS) { Text(ALERT) }
                        }
                    }
                }

                val first = onNodeWithText(GETTING_STARTED)
                first.performClick()
                waitForIdle()
                onNodeWithText(INTRODUCTION).assertExists()
                first.requestFocus()
                first.performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithText(COMPONENTS).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                onNodeWithText(INTRODUCTION).assertDoesNotExist()
                onNodeWithText(COMPONENTS).performKeyInput { pressKey(Key.A) }
            }
        }

        test("opens a menu with nested sub menus three levels deep") {
            val picked = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed(theme = reducedMotion) {
                        NavigationMenu {
                            menu(label = PRODUCTS) {
                                item(label = "Overview", onClick = { record("Overview") })
                                sub(label = SWITCHING) {
                                    sub(label = CAMPUS) {
                                        item(label = ACCESS, onClick = { record(ACCESS) })
                                    }
                                }
                            }
                        }
                    }
                }

                onNodeWithText(PRODUCTS).performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(WAIT_MILLIS)
                waitForIdle()
                onNodeWithText(SWITCHING).performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(WAIT_MILLIS)
                waitForIdle()
                onNodeWithText(CAMPUS).performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(WAIT_MILLIS)
                waitForIdle()
                onNodeWithText(ACCESS).performClick()
                waitForIdle()
                onNodeWithText(ACCESS).assertDoesNotExist()
            }

            picked shouldBe ACCESS
        }
    }

    context("pointer") {
        test("may be over an entry that disappears") {
            var isShown by mutableStateOf(true)
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        NavigationMenu {
                            item(label = COMPONENTS) { Text(ALERT) }
                            if (isShown) item(label = PRODUCTS) { Text(SWITCHING) }
                        }
                    }
                }

                onNodeWithText(PRODUCTS).performMouseInput { moveTo(center) }
                waitForIdle()
                isShown = false
                waitForIdle()
                onNodeWithText(COMPONENTS).assertExists()
            }
        }

        test("closes the open panel with a click on its trigger") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        NavigationMenu { item(label = COMPONENTS) { Text(ALERT) } }
                    }
                }

                onNodeWithText(COMPONENTS).performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(WAIT_MILLIS)
                waitForIdle()
                onNodeWithText(ALERT).assertExists()
                onNodeWithText(COMPONENTS).performMouseInput { click(center) }
                waitForIdle()
                onNodeWithText(ALERT).assertDoesNotExist()
            }
        }
    }

    context("panel width") {
        test("comes from the item, or else from the style") {
            mapOf<Dp?, Dp>(null to 256.dp, 400.dp to 400.dp).forEach { [width, expected] ->
                runComposeUiTest {
                    setContent {
                        Themed {
                            NavigationMenu {
                                item(label = COMPONENTS, width = width) {
                                    Box(modifier = Modifier.fillMaxWidth().testTag(ALERT))
                                }
                            }
                        }
                    }

                    onNodeWithText(COMPONENTS).performClick()
                    waitForIdle()
                    val inset = Theme.light().spacing(steps = 1f) * 2
                    onNodeWithTag(ALERT).assertWidthIsEqualTo(expected - inset)
                }
            }
        }
    }
})
