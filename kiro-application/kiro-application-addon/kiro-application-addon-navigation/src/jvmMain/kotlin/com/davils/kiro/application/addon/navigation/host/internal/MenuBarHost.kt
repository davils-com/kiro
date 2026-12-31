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

package com.davils.kiro.application.addon.navigation.host.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.host.WindowMenuBar
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.widget.MenuBar
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHostContent
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHostState
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.menubar.MenubarState

internal class MenuBarHost(
    private val bar: WindowMenuBar?,
    private val router: Router,
    shell: Shell,
    platform: DesktopPlatform,
) {
    private val isNative: Boolean = platform == DesktopPlatform.MacOs

    val shell: Shell = shell.takeIf { bar == null || !isNative } ?: Shell {
        Native(window)
        with(shell) { Content() }
    }

    fun isDrawnIn(window: WindowHandle): Boolean = !isNative && bar?.isShown(window) == true

    @Composable
    fun Drawn(window: WindowHandle, keys: ShortcutHostState, state: MenubarState) {
        val shown = bar ?: return
        val menu = menuOf(bar = shown, window = window) ?: return
        ShortcutHostContent(keys) {
            MenuBar(menu = menu, icons = shown.icons, state = state, options = shown.options, style = shown.style())
        }
    }

    override fun toString(): String = "MenuBarHost(${bar?.run { key.id }.orEmpty()})"

    @Composable
    private fun Native(window: WindowHandle) {
        val shown = bar ?: return
        val menu = menuOf(bar = shown, window = window) ?: return
        MenuBar(menu = menu, icons = shown.icons, options = shown.options)
    }

    @Composable
    private fun menuOf(bar: WindowMenuBar, window: WindowHandle): MenuTree? =
        remember(router, window, bar) { router.menuOf(window = window, key = bar.key) }
}
