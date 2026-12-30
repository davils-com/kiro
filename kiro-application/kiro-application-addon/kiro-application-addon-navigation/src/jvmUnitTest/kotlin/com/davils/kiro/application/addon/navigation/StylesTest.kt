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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.runLoggingComposeUiTest
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialogStyleKey
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialogStyles
import com.davils.kiro.application.addon.navigation.outlet.OutletStyleKey
import com.davils.kiro.application.addon.navigation.outlet.OutletStyles
import com.davils.kiro.application.addon.navigation.outlet.leaveDialogStyle
import com.davils.kiro.application.addon.navigation.outlet.outletStyle
import com.davils.kiro.application.addon.navigation.shell.ShellStyleKey
import com.davils.kiro.application.addon.navigation.shell.ShellStyles
import com.davils.kiro.application.addon.navigation.shell.shellStyle
import com.davils.kiro.application.addon.navigation.widget.HistoryBreadcrumbStyleKey
import com.davils.kiro.application.addon.navigation.widget.HistoryBreadcrumbStyles
import com.davils.kiro.application.addon.navigation.widget.HistoryButtonStyleKey
import com.davils.kiro.application.addon.navigation.widget.HistoryButtonStyles
import com.davils.kiro.application.addon.navigation.widget.MenuBarStyleKey
import com.davils.kiro.application.addon.navigation.widget.MenuBarStyles
import com.davils.kiro.application.addon.navigation.widget.MenuSidebarStyleKey
import com.davils.kiro.application.addon.navigation.widget.MenuSidebarStyles
import com.davils.kiro.application.addon.navigation.widget.SectionTabsStyleKey
import com.davils.kiro.application.addon.navigation.widget.SectionTabsStyles
import com.davils.kiro.application.addon.navigation.widget.historyBreadcrumbStyle
import com.davils.kiro.application.addon.navigation.widget.historyButtonStyle
import com.davils.kiro.application.addon.navigation.widget.menuBarStyle
import com.davils.kiro.application.addon.navigation.widget.menuSidebarStyle
import com.davils.kiro.application.addon.navigation.widget.sectionTabsStyle
import com.davils.kiro.application.addon.navigation.workspace.area.ViewPlaceholderStyleKey
import com.davils.kiro.application.addon.navigation.workspace.area.ViewPlaceholderStyles
import com.davils.kiro.application.addon.navigation.workspace.area.viewPlaceholderStyle
import com.davils.kiro.ui.components.alertdialog.AlertDialogSize
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbStyleKey
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dialog.DialogStyleKey
import com.davils.kiro.ui.components.empty.EmptyStyleKey
import com.davils.kiro.ui.components.menubar.MenubarStyleKey
import com.davils.kiro.ui.components.menubar.MenubarVariant
import com.davils.kiro.ui.components.sheet.SheetStyleKey
import com.davils.kiro.ui.components.sidebar.SidebarStyleKey
import com.davils.kiro.ui.components.spinner.SpinnerStyleKey
import com.davils.kiro.ui.components.tabs.TabsStyleKey
import com.davils.kiro.ui.components.tabs.TabsVariant
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.icons.lucide.ArrowLeft
import com.davils.kiro.ui.icons.lucide.ArrowRight
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldStartWith
import kotlin.time.Duration.Companion.seconds

private const val DEFAULT_ITEMS: Int = 4

private const val NOTICES: Int = 3

private val light: Theme = Theme.light()

@OptIn(ExperimentalTestApi::class)
private fun <S : Any, T : Any> readThrough(key: StyleKey<S>, styles: S, read: @Composable () -> T): T {
    val theme = light.copy(components = light.components.with(key) { _, _ -> styles })
    return runLoggingComposeUiTest<T> { log -> setContent { Themed(theme = theme) { log(read()) } } }.last()
}

private fun <T : Any> valueChecks(style: T, changed: T, name: String) {
    style shouldBe style
    style shouldNotBe changed
    style shouldNotBe Any()
    style.hashCode() shouldBe style.hashCode()
    style.toString() shouldStartWith "$name("
}

class StylesTest : FunSpec({
    context("the outlet style") {
        test("follows the motion of the theme and the dialogs and sheets of its components") {
            val style = OutletStyles.Default.resolve(light)
            style.duration shouldBe light.motion.durations.medium
            style.easing shouldBe light.motion.easings.standard
            style.initialAlpha shouldBe light.motion.overlay.initialAlpha
            style.initialScale shouldBe light.motion.overlay.initialScale
            style.overlayExit shouldBe light.motion.durations.medium
            style.dialog shouldBe light.components.resolve(key = DialogStyleKey, theme = light).resolve(light)
            style.sheet shouldBe light.components.resolve(key = SheetStyleKey, theme = light).resolve(light)
            style.isCloseButtonShown shouldBe true
            val changed = style.copy(
                duration = 1.seconds,
                easing = LinearEasing,
                slideFraction = 0f,
                initialAlpha = 1f,
                initialScale = 1f,
                overlayExit = 1.seconds,
                isCloseButtonShown = false,
            )
            valueChecks(style = style, changed = changed, name = "OutletStyle")
            style.copy() shouldBe style
            readThrough(OutletStyleKey, OutletStyles { _ -> changed }) { outletStyle() } shouldBe changed
        }
    }

    context("the leave dialog style") {
        test("uses the dialog of the theme with a destructive leave and an outlined stay") {
            val style = LeaveDialogStyles.Default.resolve(light)
            style.size shouldBe AlertDialogSize.Default
            style.leaveVariant shouldBe ButtonVariant.Destructive
            style.stayVariant shouldBe ButtonVariant.Outline
            val changed = style.copy(leaveVariant = ButtonVariant.Default, stayVariant = ButtonVariant.Ghost)
            valueChecks(style = style, changed = changed, name = "LeaveDialogStyle")
            style.copy() shouldBe style
            readThrough(LeaveDialogStyleKey, LeaveDialogStyles { _ -> changed }) { leaveDialogStyle() } shouldBe changed
        }
    }

    context("the menu styles") {
        test("use the sidebar and the menubar of the theme") {
            val sidebar = MenuSidebarStyles.Default.resolve(light)
            sidebar.sidebar shouldBe light.components.resolve(key = SidebarStyleKey, theme = light).resolve(light)
            val wider = sidebar.copy(sidebar = sidebar.sidebar.copy(width = sidebar.sidebar.iconWidth))
            valueChecks(style = sidebar, changed = wider, name = "MenuSidebarStyle")
            readThrough(MenuSidebarStyleKey, MenuSidebarStyles { _ -> wider }) { menuSidebarStyle() } shouldBe wider
            val bar = MenuBarStyles.Default.resolve(light, MenubarVariant.Default)
            val menubars = light.components.resolve(key = MenubarStyleKey, theme = light)
            bar.menubar shouldBe menubars.resolve(light, MenubarVariant.Default)
            val plain = MenuBarStyles.Default.resolve(light, MenubarVariant.Plain)
            plain.menubar shouldBe menubars.resolve(light, MenubarVariant.Plain)
            val dark = MenuBarStyles.Default.resolve(Theme.dark(), MenubarVariant.Default)
            valueChecks(style = bar, changed = dark, name = "MenuBarStyle")
            bar.copy() shouldBe bar
            readThrough(MenuBarStyleKey, MenuBarStyles { _, _ -> dark }) { menuBarStyle() } shouldBe dark
        }
    }

    context("the history styles") {
        test("use the breadcrumb of the theme and ghost icon buttons with arrows") {
            val breadcrumb = HistoryBreadcrumbStyles.Default.resolve(light)
            breadcrumb.breadcrumb shouldBe light.components.resolve(key = BreadcrumbStyleKey, theme = light).resolve(
                light,
            )
            breadcrumb.maxItems shouldBe DEFAULT_ITEMS
            val shorter = breadcrumb.copy(maxItems = 2)
            valueChecks(style = breadcrumb, changed = shorter, name = "HistoryBreadcrumbStyle")
            readThrough(HistoryBreadcrumbStyleKey, HistoryBreadcrumbStyles { _ -> shorter }) {
                historyBreadcrumbStyle()
            } shouldBe shorter
            val button = HistoryButtonStyles.Default.resolve(light)
            val buttons = light.components.resolve(key = ButtonStyleKey, theme = light)
            button.button shouldBe buttons.resolve(theme = light, variant = ButtonVariant.Ghost, size = ButtonSize.Icon)
            button.backIcon shouldBe Lucide.ArrowLeft
            button.forwardIcon shouldBe Lucide.ArrowRight
            val swapped = button.copy(backIcon = Lucide.ArrowRight, forwardIcon = Lucide.ArrowLeft)
            valueChecks(style = button, changed = swapped, name = "HistoryButtonStyle")
            readThrough(HistoryButtonStyleKey, HistoryButtonStyles { _ -> swapped }) { historyButtonStyle() } shouldBe
                swapped
        }
    }

    context("the section tabs style") {
        test("uses the default tabs of the theme two steps above the outlet") {
            val style = SectionTabsStyles.Default.resolve(light)
            style.tabs shouldBe light.components.resolve(key = TabsStyleKey, theme = light).resolve(
                light,
                TabsVariant.Default,
            )
            style.gap shouldBe light.spacing(2f)
            val changed = style.copy(gap = light.spacing(4f))
            valueChecks(style = style, changed = changed, name = "SectionTabsStyle")
            readThrough(SectionTabsStyleKey, SectionTabsStyles { _ -> changed }) { sectionTabsStyle() } shouldBe changed
        }
    }

    context("the placeholder style") {
        test("uses the empty state and the spinner of the theme and says what is wrong") {
            val style = ViewPlaceholderStyles.Default.resolve(light)
            style.empty shouldBe light.components.resolve(key = EmptyStyleKey, theme = light).resolve(light)
            style.loading shouldBe light.components.resolve(key = SpinnerStyleKey, theme = light).resolve(light)
            style.reloadVariant shouldBe ButtonVariant.Outline
            setOf(style.missing, style.refused, style.failed).size shouldBe NOTICES
            val notice = style.failed.copy(icon = null, title = "Broken")
            valueChecks(style = style.failed, changed = notice, name = "ViewNotice")
            style.failed.copy() shouldBe style.failed
            val changed = style.copy(loadingDelay = 1.seconds, failed = notice)
            valueChecks(style = style, changed = changed, name = "ViewPlaceholderStyle")
            style.copy() shouldBe style
            readThrough(ViewPlaceholderStyleKey, ViewPlaceholderStyles { _ -> changed }) {
                viewPlaceholderStyle()
            } shouldBe changed
        }
    }

    context("the shell style") {
        test("uses the background, the spacing and a thin border of the theme") {
            val style = ShellStyles.Default.resolve(light)
            style.background shouldBe light.colors.surface.canvas
            style.toolbarPadding shouldBe light.spacing(2f)
            style.toolbarGap shouldBe light.spacing(1f)
            style.divider shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            val changed = style.copy(background = Color.Transparent, toolbarGap = light.spacing(3f))
            valueChecks(style = style, changed = changed, name = "ShellStyle")
            style.copy() shouldBe style
            readThrough(ShellStyleKey, ShellStyles { _ -> changed }) { shellStyle() } shouldBe changed
        }
    }
})
