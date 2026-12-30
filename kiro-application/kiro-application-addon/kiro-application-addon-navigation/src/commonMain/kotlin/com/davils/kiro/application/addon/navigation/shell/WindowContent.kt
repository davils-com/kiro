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

package com.davils.kiro.application.addon.navigation.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.input.NavigationInput
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.shell.internal.ShellScopeImpl
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHostState
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutHostState
import com.davils.kiro.application.addon.shortcut.keymap.Keymap

/**
 * Draws [window] through [shell] with the inputs of the navigation bound: the content of a window, which the window
 * hosts of the desktop and of the web call for each window, and which a test calls with a fake window.
 *
 * The shortcuts of the menus the kind of [window] declares, and of the menus of [shortcuts], are bound through
 * [NavigationInput]; a kind that declares no menus shows every menu, but binds only the shortcuts of [shortcuts].
 *
 * @param window the window.
 * @param shell the shell.
 * @param modifier the modifier of the content.
 * @param menus returns the live menu of a key as the window shows it, or `null` when it does not.
 * @param shortcuts the keys of further menus whose shortcuts are bound.
 * @param keymap the keymap, or null for the keys the menus are described with.
 * @param leaveDialog shows the pending question of the leave confirmation of the window, or `null` while none is.
 * @param keys the state that takes keys from elements beside the content, such as the title bar.
 * @since 1.0.0
 */
@Composable
public fun WindowContent(
    window: WindowHandle,
    shell: Shell,
    modifier: Modifier = Modifier,
    menus: (key: MenuKey) -> MenuTree? = { _ -> null },
    shortcuts: Set<MenuKey> = emptySet(),
    keymap: Keymap? = null,
    leaveDialog: @Composable (request: LeaveRequest?, confirmation: LeaveConfirmation) -> Unit = { request, asked ->
        LeaveDialog(request = request, onLeave = asked::confirm, onStay = asked::cancel)
    },
    keys: ShortcutHostState = rememberShortcutHostState(),
) {
    val scope = remember(window, menus, leaveDialog) {
        ShellScopeImpl(window = window, menus = menus, leaveDialog = leaveDialog)
    }
    val bound = remember(window, menus, shortcuts) {
        val wanted = window.kind.menus + shortcuts
        wanted.mapNotNull(menus)
    }
    NavigationInput(pages = window.pages, modifier = modifier, menus = bound, keymap = keymap, keys = keys) {
        with(shell) { scope.Content() }
    }
}

/**
 * Draws [window] of [router] through [shell], with the menus of the router; see the other `WindowContent`.
 *
 * @param router the router that opened [window].
 * @param window the window.
 * @param shell the shell.
 * @param modifier the modifier of the content.
 * @param shortcuts the keys of further menus whose shortcuts are bound.
 * @param leaveDialog shows the pending question of the leave confirmation of the window, or `null` while none is.
 * @param keys the state that takes keys from elements beside the content, such as the title bar.
 * @since 1.0.0
 */
@Composable
public fun WindowContent(
    router: Router,
    window: WindowHandle,
    shell: Shell,
    modifier: Modifier = Modifier,
    shortcuts: Set<MenuKey> = emptySet(),
    leaveDialog: @Composable (request: LeaveRequest?, confirmation: LeaveConfirmation) -> Unit = { request, asked ->
        LeaveDialog(request = request, onLeave = asked::confirm, onStay = asked::cancel)
    },
    keys: ShortcutHostState = rememberShortcutHostState(),
) {
    val menus = remember(router, window) { { key: MenuKey -> router.menuOf(window = window, key = key) } }
    WindowContent(
        window = window,
        shell = shell,
        modifier = modifier,
        menus = menus,
        shortcuts = shortcuts,
        keymap = router.keymap,
        leaveDialog = leaveDialog,
        keys = keys,
    )
}
