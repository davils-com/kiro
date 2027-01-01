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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.shell.PlainShell
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.ui.internal.InterfacePlatform
import com.davils.kiro.application.addon.navigation.ui.internal.platformInterface
import com.davils.kiro.application.addon.navigation.ui.internal.systemPreferences
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.PreferenceSource
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kore.core.validation.Validatable

/**
 * Describes how the addon Navigation shows the application to its user: its theme, the shell of its windows, their
 * titles and their leave dialog. What exists on one platform only is described in a block of that platform, `desktop`
 * on the JVM and `browser` in the browser.
 *
 * Without a call the theme is [appearanceTheme], the one the appearance of the application names, a window shows
 * nothing but its pages, and its title is that of its top page.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class InterfaceBuilder internal constructor() : ValidatingBuilder<InterfaceConfiguration>() {
    private var theme: @Composable (Appearance) -> Theme = { appearance -> appearanceTheme(appearance) }
    private var shell: (Router) -> Shell = { _ -> PlainShell() }
    private var title: (WindowHandle, String) -> String = { _, text -> text }
    private val shortcuts: MutableSet<MenuKey> = mutableSetOf()
    private var leaveDialog: @Composable (LeaveRequest?, LeaveConfirmation) -> Unit = { request, asked ->
        LeaveDialog(request = request, onLeave = asked::confirm, onStay = asked::cancel)
    }
    private var preferences: PreferenceSource = systemPreferences()
    private var platform: InterfacePlatform? = null

    override val subject: String get() = "interface"

    /**
     * Sets the theme of everything the application shows: its windows, its tray, its menus and its start screen. It is
     * read again when the appearance or a state it reads changes, so it changes while the application runs. Reduced
     * motion and the scale of the texts are applied to every theme. Light and dark are up to it, such as with
     * [Appearance.isDark], and so is a strong contrast: take [Theme.highContrast] while the contrast of
     * [com.davils.kiro.ui.core.accessibility.LocalAccessibilityPreferences] is high, as the theme of Kiro does. A theme
     * made from [appearanceTheme] does all of this and keeps the theme the person chose.
     *
     * @param theme returns the theme for the appearance of the application.
     * @since 1.0.0
     */
    public fun theme(theme: @Composable (appearance: Appearance) -> Theme) {
        checkOpen()
        this.theme = theme
    }

    /**
     * Sets the frame of every window around its pages.
     *
     * @param shell the shell.
     * @since 1.0.0
     */
    public fun shell(shell: Shell) {
        checkOpen()
        this.shell = { _ -> shell }
    }

    /**
     * Sets the frame of every window around its pages, for a shell that opens windows or links of its own.
     *
     * @param create creates the shell for the navigation that runs, once.
     * @since 1.0.0
     */
    public fun shell(create: (router: Router) -> Shell) {
        checkOpen()
        shell = create
    }

    /**
     * Sets the title of a window, the document of a browser among them.
     *
     * @param title returns the title from that of the top page of the window.
     * @since 1.0.0
     */
    public fun title(title: (window: WindowHandle, title: String) -> String) {
        checkOpen()
        this.title = title
    }

    /**
     * Binds the shortcuts of further menus in every window, next to those of its kind.
     *
     * @param keys the keys of the menus.
     * @since 1.0.0
     */
    public fun shortcuts(vararg keys: MenuKey) {
        checkOpen()
        shortcuts += keys
    }

    /**
     * Sets what asks the user before a window leaves a page whose guard wants a confirmation.
     *
     * @param dialog shows the pending question, or `null` while none is.
     * @since 1.0.0
     */
    public fun leaveDialog(dialog: @Composable (request: LeaveRequest?, confirmation: LeaveConfirmation) -> Unit) {
        checkOpen()
        leaveDialog = dialog
    }

    /**
     * Sets what tells the wishes of the person for contrast, motion and the size of the texts; by default the system
     * does. The [Appearance] of the application is put over it.
     *
     * @param source the source of the preferences.
     * @since 1.0.0
     */
    public fun preferences(source: PreferenceSource) {
        checkOpen()
        preferences = source
    }

    internal fun <C : Validatable, B : ValidatingBuilder<C>> platform(
        builder: B,
        block: B.() -> Unit,
        present: (C) -> InterfacePlatform,
    ) {
        val described = nested(builder = builder, property = InterfaceConfiguration::platform, block = block) ?: return
        platform = present(described)
    }

    override fun assemble(): InterfaceConfiguration = InterfaceConfiguration(
        theme = theme,
        shell = shell,
        title = title,
        shortcuts = shortcuts.toSet(),
        leaveDialog = leaveDialog,
        preferences = preferences,
        platform = platform ?: platformInterface(),
    )
}
