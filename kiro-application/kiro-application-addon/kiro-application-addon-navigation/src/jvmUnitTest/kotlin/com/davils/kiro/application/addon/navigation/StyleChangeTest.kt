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

package com.davils.kiro.application.addon.navigation

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.application.addon.navigation.bench.BACK
import com.davils.kiro.application.addon.navigation.bench.EDITOR_PAGE
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.PICKER_PAGE
import com.davils.kiro.application.addon.navigation.bench.Picker
import com.davils.kiro.application.addon.navigation.bench.PickerRoute
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.Reports
import com.davils.kiro.application.addon.navigation.bench.ReportsRoute
import com.davils.kiro.application.addon.navigation.bench.TAG
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.outlet.OutletStyle
import com.davils.kiro.application.addon.navigation.outlet.OutletStyles
import com.davils.kiro.application.addon.navigation.outlet.leaveDialogStyle
import com.davils.kiro.application.addon.navigation.outlet.outletStyle
import com.davils.kiro.application.addon.navigation.shell.TabbedShell
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.shell.shellStyle
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.widget.BackButton
import com.davils.kiro.application.addon.navigation.widget.HistoryBreadcrumb
import com.davils.kiro.application.addon.navigation.widget.MenuBar
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.application.addon.navigation.widget.SectionTabs
import com.davils.kiro.application.addon.navigation.widget.historyBreadcrumbStyle
import com.davils.kiro.application.addon.navigation.widget.historyButtonStyle
import com.davils.kiro.application.addon.navigation.widget.menuBarStyle
import com.davils.kiro.application.addon.navigation.widget.menuSidebarStyle
import com.davils.kiro.application.addon.navigation.widget.sectionTabsStyle
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThanOrEqualTo
import io.kotest.matchers.shouldBe

private fun outletStyleOf(): OutletStyle = OutletStyles.Default.resolve(Theme.light())

@OptIn(ExperimentalTestApi::class)
class StyleChangeTest : FunSpec({
    context("a changed style") {
        test("widens a menu sidebar") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent {
                    Themed {
                        val style = menuSidebarStyle()
                        val wide = style.copy(sidebar = style.sidebar.copy(width = 400.dp))
                        MenuSidebar(menu = menu, modifier = Modifier.testTag(TAG), style = wide)
                    }
                }
                val bounds = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                bounds.width shouldBeGreaterThanOrEqualTo 400.dp
            }
        }

        test("moves the menus of a menu bar") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent {
                    Themed {
                        val style = menuBarStyle()
                        MenuBar(menu = menu, style = style.copy(menubar = style.menubar.copy(padding = 40.dp)))
                    }
                }
                onNodeWithText("Go").getUnclippedBoundsInRoot().left shouldBeGreaterThanOrEqualTo 40.dp
            }
        }

        test("folds a history breadcrumb sooner") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        HistoryBreadcrumb(
                            pages = bench.pages,
                            style = historyBreadcrumbStyle().copy(maxItems = 2),
                        )
                    }
                }
                bench.openServers(count = 2L)
                waitFor("Server 2")
                onNodeWithText("Server 1").assertDoesNotExist()
            }
        }

        test("widens a history button") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        val style = historyButtonStyle()
                        BackButton(
                            pages = bench.pages,
                            style = style.copy(button = style.button.copy(minWidth = 80.dp)),
                        )
                    }
                }
                val bounds = onNodeWithContentDescription(BACK).getUnclippedBoundsInRoot()
                bounds.width shouldBeGreaterThanOrEqualTo 80.dp
            }
        }

        test("spaces section tabs further from their section") {
            benchUiTest { bench ->
                val _ = bench.real { pages.navigate(Reports, ReportsRoute) {} }
                val sections = bench.sections()
                setContent {
                    Themed {
                        SectionTabs(
                            sections = sections,
                            style = sectionTabsStyle().copy(gap = 100.dp),
                            content = { _, _ -> Text("Shown") },
                        )
                    }
                }
                val tab = onNodeWithText("Charts").getUnclippedBoundsInRoot()
                onNodeWithText("Shown").getUnclippedBoundsInRoot().top shouldBeGreaterThanOrEqualTo tab.bottom + 100.dp
            }
        }

        test("pads the toolbar of a shell") {
            benchUiTest(navigation = menuNavigation) { bench ->
                setContent {
                    Themed {
                        val style = shellStyle().copy(toolbarPadding = 60.dp)
                        WindowContent(
                            router = bench.router,
                            window = bench.window,
                            shell = TabbedShell(Primary, style),
                        )
                    }
                }
                onNodeWithContentDescription(BACK).getUnclippedBoundsInRoot().left shouldBeGreaterThanOrEqualTo 60.dp
            }
        }

        test("hides the close button of a dialog destination") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        val style = outletStyle()
                        Outlet(
                            pages = bench.pages,
                            style = style.copy(isCloseButtonShown = false),
                        )
                    }
                }
                val _ = bench.real { pages.navigate(Picker, PickerRoute) {} }
                waitFor(PICKER_PAGE)
                onNodeWithContentDescription(outletStyleOf().dialog.closeLabel).assertDoesNotExist()
            }
        }

        test("swaps the buttons and the texts of a leave dialog") {
            benchUiTest { bench ->
                setContent {
                    Themed {
                        Outlet(
                            pages = bench.pages,
                            leaveDialog = { request, confirmation ->
                                LeaveDialog(
                                    request = request,
                                    onLeave = confirmation::confirm,
                                    onStay = confirmation::cancel,
                                    title = { asked -> "Leave ${asked.entry.destination.id}?" },
                                    description = { _ -> "Unsaved" },
                                    style = leaveDialogStyle().copy(
                                        leaveVariant = ButtonVariant.Default,
                                        leaveLabel = "Discard",
                                        stayLabel = "Keep",
                                    ),
                                )
                            },
                        )
                    }
                }
                val _ = bench.real { pages.navigate(Editor, EditorRoute) {} }
                waitFor(EDITOR_PAGE)
                val leaving = bench.async { pages.back() }
                waitFor("Leave editor?")
                onNodeWithText("Unsaved").assertExists()
                onNodeWithText("Keep").assertExists()
                onNodeWithText("Discard").performClick()
                leaving.await().isSuccess shouldBe true
                bench.routes() shouldBe listOf(HomeRoute)
            }
        }
    }
})
