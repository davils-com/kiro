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

package com.davils.kiro.ui.components.sidebar

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus
import com.davils.kiro.ui.icons.lucide.User
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val HOME: String = "Home"
private const val INBOX: String = "Inbox"
private const val TOGGLE: String = "Toggle Sidebar"
private const val RAIL_LINE: Int = 7

@OptIn(ExperimentalTestApi::class)
class SidebarTest : FunSpec({
    context("styles") {
        test("are sixty-four steps wide, twelve as icons and use the sidebar colors") {
            val light = Theme.light()
            val style = SidebarStyles.Default.resolve(light)

            style.width shouldBe light.spacing(steps = 64f)
            style.iconWidth shouldBe light.spacing(steps = 12f)
            style.section shouldBe light.spacing(2f)
            style.buttonPadding shouldBe light.spacing(2f)
            style.actionSize shouldBe light.spacing(steps = 5f)
            style.iconSize shouldBe light.sizes.md.icon
            style.railWidth shouldBe light.spacing(steps = 6f)
            style.container shouldBe light.colors.surface.raised
            style.accent shouldBe light.colors.fill.hover
        }

        test("take the heights of their rows from the control sizes, which follow the density") {
            val compact = Theme.light().copy(sizes = ControlSizes.from(density = ControlDensity.Compact))
            val style = SidebarStyles.Default.resolve(compact)

            style.labelHeight shouldBe compact.sizes.md.height
            style.subHeight shouldBe compact.sizes.sm.height
        }
    }

    context("state") {
        test("toggles and opens on request") {
            val state = SidebarState(isInitiallyOpen = false)

            state.toggle()
            state.isOpen shouldBe true
            state.show(isOpen = false)
            state.isOpen shouldBe false
        }
    }

    context("sidebar") {
        test("shows its parts and slides away with the trigger") {
            val state = SidebarState()
            val clicked = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed(theme = reducedMotion) {
                        SidebarProvider(state = state) {
                            Sidebar(modifier = Modifier.testTag(TAG), isRailShown = true) {
                                SidebarHeader { SidebarInput(value = "", onValueChange = {}, placeholder = "Search") }
                                SidebarSeparator()
                                SidebarContent {
                                    SidebarGroup(
                                        action = {
                                            SidebarGroupAction(
                                                onClick = {},
                                                icon = Lucide.Plus,
                                                contentDescription = "Add",
                                            )
                                        },
                                    ) {
                                        SidebarGroupLabel(text = "Application")
                                        SidebarGroupContent {
                                            SidebarMenu {
                                                SidebarMenuItem {
                                                    SidebarMenuButton(
                                                        onClick = { record(HOME) },
                                                        isActive = true,
                                                        tooltip = HOME,
                                                    ) {
                                                        Icon(
                                                            icon = Lucide.User,
                                                            placement = IconPlacement.Inline,
                                                        )
                                                        Text(HOME)
                                                    }
                                                    SidebarMenuBadge(text = "24")
                                                    SidebarMenuAction(
                                                        onClick = {},
                                                        icon = Lucide.Plus,
                                                        contentDescription = "More",
                                                    )
                                                }
                                                SidebarMenuItem {
                                                    SidebarMenuButton(
                                                        onClick = { record(INBOX) },
                                                        isOutlined = true,
                                                        size = SidebarMenuButtonSize.Sm,
                                                    ) {
                                                        Text(INBOX)
                                                    }
                                                }
                                                SidebarMenuSkeleton(isIconShown = true)
                                            }
                                        }
                                    }
                                }
                                SidebarFooter { Text("Footer") }
                            }
                            SidebarInset { SidebarTrigger() }
                        }
                    }
                }

                onNodeWithTag(TAG).assertWidthIsEqualTo(256.dp)
                onNodeWithText(INBOX).performMouseInput { moveTo(center) }
                onNodeWithText(INBOX).performClick()
                onNodeWithText(HOME).performClick()
                val toggles = onAllNodesWithContentDescription(TOGGLE)
                toggles[1].performClick()
                waitForIdle()
                state.isOpen shouldBe false
                toggles[0].performMouseInput { moveTo(center) }
                toggles[0].performClick()
                waitForIdle()
            }

            clicked shouldBe HOME
            state.isOpen shouldBe true
        }

        test("is out of reach of the keyboard once it has left the window, and gives up the focus") {
            val state = SidebarState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SidebarProvider(state = state) {
                            Sidebar { Button(onClick = {}, modifier = Modifier.testTag(INBOX)) { Text(INBOX) } }
                            Button(onClick = {}, modifier = Modifier.testTag(HOME)) { Text(HOME) }
                        }
                    }
                }
                onNodeWithTag(INBOX).requestFocus()
                runOnIdle { state.show(isOpen = false) }
                onNodeWithTag(INBOX).assertDoesNotExist()
                repeat(2) {
                    onRoot().performKeyInput { pressKey(Key.Tab) }
                    onNodeWithTag(HOME).assertIsFocused()
                }
                runOnIdle { state.show(isOpen = true) }
                onNodeWithTag(INBOX).assertIsDisplayed()
            }
        }

        test("leaves the shortcut to an element that uses it, such as an editor for bold text") {
            val state = SidebarState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SidebarProvider(state = state) {
                            val editor = Modifier.testTag(TAG).size(8.dp).onKeyEvent { true }
                            Box(modifier = editor.focusable())
                        }
                    }
                }

                onNodeWithTag(TAG).requestFocus()
                onNodeWithTag(TAG).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.B) } }
                waitForIdle()
                state.isOpen shouldBe true
            }
        }

        test("collapses to icons with the shortcut and shows tooltips") {
            val state = SidebarState()

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SidebarProvider(state = state, variant = SidebarVariant.Floating) {
                            Sidebar(
                                modifier = Modifier.testTag(TAG),
                                collapsible = SidebarCollapsible.Icon,
                                side = Side.End,
                            ) {
                                SidebarGroup {
                                    SidebarGroupLabel(text = "Group")
                                    SidebarMenu {
                                        SidebarMenuItem {
                                            SidebarMenuButton(onClick = {}, tooltip = HOME) {
                                                Icon(icon = Lucide.User, placement = IconPlacement.Inline)
                                                Text(HOME)
                                            }
                                            SidebarMenuBadge(text = "1")
                                            SidebarMenuAction(
                                                onClick = {},
                                                icon = Lucide.Plus,
                                                contentDescription = "More",
                                            )
                                        }
                                        SidebarBrand(title = "Hidden", logo = Lucide.User)
                                    }
                                }
                            }
                            SidebarInset {
                                Button(
                                    onClick = {},
                                    modifier = Modifier.testTag("focus"),
                                ) { Text("Focus") }
                            }
                        }
                    }
                }

                val focus = onNodeWithTag("focus")
                focus.requestFocus()
                focus.performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.B) } }
                waitForIdle()
                state.isOpen shouldBe false
                onNodeWithTag(TAG).assertWidthIsEqualTo(64.dp)
                onNodeWithText("Hidden").assertDoesNotExist()
                onNodeWithText(HOME).performMouseInput { moveTo(center) }
                waitForIdle()
            }
        }

        test("sizes its menu buttons by the control sizes of the theme") {
            val compact = reducedMotion.copy(sizes = ControlSizes.from(density = ControlDensity.Compact))

            runComposeUiTest {
                setContent {
                    Themed(theme = compact) {
                        SidebarMenuButton(onClick = {}, modifier = Modifier.testTag(TAG)) { Text(HOME) }
                        SidebarMenuButton(
                            onClick = {},
                            modifier = Modifier.testTag(INBOX),
                            size = SidebarMenuButtonSize.Lg,
                        ) { Text(INBOX) }
                    }
                }

                onNodeWithTag(TAG).assertHeightIsEqualTo(compact.sizes.md.height)
                onNodeWithTag(INBOX).assertHeightIsEqualTo(compact.spacing(steps = 12f))
            }
        }

        test("shows a rail that is a large target and stays clear of the items") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SidebarProvider(state = SidebarState(), modifier = Modifier.height(48.dp)) {
                            Sidebar(modifier = Modifier.testTag(TAG), isRailShown = true) {
                                SidebarGroup {
                                    SidebarMenuItem {
                                        SidebarMenuButton(onClick = {}) { Text(HOME) }
                                        SidebarMenuAction(
                                            onClick = {},
                                            icon = Lucide.Plus,
                                            contentDescription = "More",
                                        )
                                    }
                                }
                            }
                            SidebarInset { Text("Main") }
                        }
                    }
                }

                val sidebar = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                val rail = onNodeWithContentDescription(TOGGLE).getUnclippedBoundsInRoot()
                rail.width shouldBe 24.dp
                sidebar.right - rail.left shouldBe 8.dp
                findings() shouldBe emptyList()
            }
        }

        test("shows the keyboard focus on its rail in the ring color") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SidebarProvider(state = SidebarState(), modifier = Modifier.height(48.dp)) {
                            Sidebar(isRailShown = true) { Text("Fixed") }
                            SidebarInset { Text("Main") }
                        }
                    }
                }

                val rail = onNodeWithContentDescription(TOGGLE)
                val idle = rail.captureToImage().toPixelMap()
                onRoot().performKeyInput { pressKey(Key.Tab) }
                waitForIdle()
                rail.assertIsFocused()
                val focused = rail.captureToImage().toPixelMap()
                idle[RAIL_LINE, idle.height / 2] shouldNotBe reducedMotion.colors.stroke.focus
                focused[RAIL_LINE, focused.height / 2] shouldBe reducedMotion.colors.stroke.focus
            }
        }

        test("lays out the inset variant and a fixed sidebar") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        SidebarProvider(
                            state = SidebarState(isInitiallyOpen = false),
                            variant = SidebarVariant.Inset,
                        ) {
                            Sidebar(
                                modifier = Modifier.testTag(TAG),
                                collapsible = SidebarCollapsible.None,
                            ) { Text("Fixed") }
                            SidebarInset { Text("Main") }
                        }
                    }
                }

                onNodeWithTag(TAG).assertWidthIsEqualTo(256.dp)
                onNodeWithText("Main").assertExists()
            }
        }
    }
})
