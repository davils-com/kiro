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

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.application.addon.navigation.bench.Bench
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.Reports
import com.davils.kiro.application.addon.navigation.bench.ReportsRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.input.NavigationInput
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.outlet.leaveDialogStyle
import com.davils.kiro.application.addon.navigation.outlet.outletStyle
import com.davils.kiro.application.addon.navigation.shell.PlainShell
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.stack.SectionRouter
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.application.addon.navigation.widget.BackButton
import com.davils.kiro.application.addon.navigation.widget.ForwardButton
import com.davils.kiro.application.addon.navigation.widget.HistoryBreadcrumb
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.application.addon.navigation.widget.MenuBar
import com.davils.kiro.application.addon.navigation.widget.MenuBreadcrumb
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.application.addon.navigation.widget.MenuSidebarGroups
import com.davils.kiro.application.addon.navigation.widget.SectionTabs
import com.davils.kiro.application.addon.navigation.widget.badgeText
import com.davils.kiro.application.addon.navigation.widget.historyBreadcrumbStyle
import com.davils.kiro.application.addon.navigation.widget.historyButtonStyle
import com.davils.kiro.application.addon.navigation.widget.menuBarStyle
import com.davils.kiro.application.addon.navigation.widget.menuSidebarStyle
import com.davils.kiro.application.addon.navigation.widget.sectionTabsStyle
import com.davils.kiro.application.addon.navigation.workspace.area.ViewPlaceholder
import com.davils.kiro.application.addon.navigation.workspace.area.viewPlaceholderStyle
import com.davils.kiro.application.addon.navigation.workspace.fixture.WaitingView
import com.davils.kiro.application.addon.shortcut.key.shortcutText
import com.davils.kiro.ui.components.breadcrumb.breadcrumbStyle
import com.davils.kiro.ui.components.menubar.MenubarVariant
import com.davils.kiro.ui.components.sidebar.SidebarCollapsible
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ROUNDS: Int = 3
private const val FIXED: String = "fixed"

@Composable
private fun Menus(menu: MenuTree, label: String, isOdd: Boolean) {
    MenuSidebar(
        menu = menu,
        modifier = Modifier,
        collapsible = SidebarCollapsible.Offcanvas,
        groups = MenuSidebarGroups.Labelled,
        filter = { _ -> isOdd },
        icons = IconResolver.Lucide,
        badge = ::badgeText,
        groupBadge = { _, count -> "$count".takeIf { isOdd } },
        style = menuSidebarStyle(),
        header = { Text(label) },
        empty = { Text(label) },
        footer = null,
    )
    MenuBreadcrumb(
        menu = menu,
        modifier = Modifier,
        root = label,
        isBranching = isOdd,
        icons = IconResolver.Lucide,
        style = breadcrumbStyle(),
    )
}

@Composable
private fun Everything(bench: Bench, menu: MenuTree, sections: SectionRouter, label: String, isOdd: Boolean) {
    Column(modifier = Modifier) {
        NavigationInput(
            pages = bench.pages,
            modifier = Modifier,
            menus = listOf(menu),
            keymap = null,
            isEnabled = !isOdd,
            isSystemBackEnabled = isOdd,
        ) { Text(label) }
        Outlet(
            pages = bench.pages,
            modifier = Modifier,
            style = outletStyle(),
            leaveDialog = { request, confirmation ->
                LeaveDialog(
                    request = request,
                    onLeave = confirmation::confirm,
                    onStay = confirmation::cancel,
                    modifier = Modifier,
                    title = { _ -> label },
                    description = { _ -> label },
                    style = leaveDialogStyle(),
                )
            },
        )
        Menus(menu = menu, label = label, isOdd = isOdd)
        ViewPlaceholder(view = WaitingView, onReload = {}, modifier = Modifier, style = viewPlaceholderStyle())
        MenuBar(
            menu = menu,
            modifier = Modifier,
            icons = IconResolver.None,
            shortcut = { binding -> shortcutText(binding) },
            looseLabel = label,
            variant = MenubarVariant.Default,
            style = menuBarStyle(),
        )
        HistoryBreadcrumb(
            pages = bench.pages,
            modifier = Modifier,
            ellipsisDescription = label,
            style = historyBreadcrumbStyle(),
        )
        BackButton(pages = bench.pages, modifier = Modifier, contentDescription = label, style = historyButtonStyle())
        ForwardButton(
            pages = bench.pages,
            modifier = Modifier,
            contentDescription = label,
            style = historyButtonStyle(),
        )
        SectionTabs(sections = sections, modifier = Modifier, label = { _ -> label }, style = sectionTabsStyle())
    }
}

@Composable
private fun Windows(bench: Bench, label: String) {
    WindowContent(
        window = bench.window,
        shell = PlainShell(),
        modifier = Modifier,
        menus = { _ -> null },
        shortcuts = emptySet(),
        keymap = null,
        leaveDialog = { _, _ -> Text(label) },
    )
    WindowContent(
        router = bench.router,
        window = bench.window,
        shell = PlainShell(),
        modifier = Modifier,
        shortcuts = setOf(Primary),
        leaveDialog = { _, _ -> Text(label) },
    )
}

@OptIn(ExperimentalTestApi::class)
class RecompositionTest : FunSpec({
    context("the composables of the navigation") {
        test("take every argument explicitly and recompose with changed and unchanged arguments") {
            val round = mutableIntStateOf(0)
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                val _ = bench.real { pages.navigate(Reports, ReportsRoute) {} }
                val sections = bench.sections()
                setContent {
                    Themed {
                        val tick = round.intValue
                        val isOdd = tick % 2 == 1
                        val label = "Round $tick"
                        Everything(bench = bench, menu = menu, sections = sections, label = label, isOdd = isOdd)
                        Everything(bench = bench, menu = menu, sections = sections, label = FIXED, isOdd = false)
                        Windows(bench = bench, label = "Round $tick")
                        Windows(bench = bench, label = FIXED)
                    }
                }
                repeat(ROUNDS) { _ ->
                    round.intValue += 1
                    waitForIdle()
                }
            }
            round.intValue shouldBe ROUNDS
        }
    }
})
