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

package com.davils.kiro.application.addon.navigation.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.davils.kiro.application.addon.navigation.input.internal.mouseHistory
import com.davils.kiro.application.addon.navigation.input.internal.shortcutOf
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHost
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHostState
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutHostState
import com.davils.kiro.application.addon.shortcut.edit.EditActions
import com.davils.kiro.application.addon.shortcut.edit.EditShortcuts
import com.davils.kiro.application.addon.shortcut.keymap
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.ui.core.focus.LocalFocusRegions
import kotlinx.coroutines.launch

/**
 * Binds the inputs of the navigation of a window around [content]:
 *
 * - the actions of [NavigationActions] and the entries of [menus], with the keys of [keymap] or, without one, the keys
 *   they are described with. The element with the focus gets its keys first, so that a text field keeps those it edits
 *   with; while a dialog or a sheet is open, all of them rest;
 * - the back and forward buttons of a mouse;
 * - the system back of the platform through the navigation events of Compose, while the stack has an entry to go
 *   back to and no dialog or sheet is open, which close themselves on Escape. On the desktop the system back is the
 *   Escape key.
 *
 * It is a `ShortcutHost`, so that the content handles actions of its own with `ShortcutHandler` and `ShortcutScope`.
 * The window always has an element with the focus: the host takes it when it enters the composition and takes it back
 * when the focused element disappears.
 *
 * @param pages the page router of the window.
 * @param modifier the modifier of the box around [content].
 * @param menus the menus whose shortcuts are bound.
 * @param keymap the keymap, or null for the keys the actions are described with.
 * @param isEnabled whether the inputs are bound.
 * @param isSystemBackEnabled whether the system back goes back in [pages].
 * @param keys the state that takes keys from elements beside [content], such as the title bar.
 * @param content the content of the window.
 * @since 1.0.0
 */
@Composable
public fun NavigationInput(
    pages: PageRouter,
    modifier: Modifier = Modifier,
    menus: List<MenuTree> = emptyList(),
    keymap: Keymap? = null,
    isEnabled: Boolean = true,
    isSystemBackEnabled: Boolean = true,
    keys: ShortcutHostState = rememberShortcutHostState(),
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val described = remember(scope) { keymap(scope) }
    val stack by pages.stack.collectAsState()
    val isBackHandled = isEnabled && isSystemBackEnabled && stack.hasBack && stack.overlays.isEmpty()
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = isBackHandled,
    ) { scope.launch { val _ = pages.back() } }
    ShortcutHost(
        keymap = keymap ?: described,
        modifier = modifier.mouseHistory(pages = pages, isEnabled = isEnabled, scope = scope),
        state = keys,
    ) {
        Regions(isEnabled)
        ShortcutHandler(NavigationActions.Back, isEnabled = isEnabled && stack.hasBack) { val _ = pages.back() }
        ShortcutHandler(NavigationActions.Forward, isEnabled = isEnabled && stack.hasForward) {
            val _ = pages.forward()
        }
        menus.forEach { menu ->
            key(menu) { MenuKeys(menu = menu, keymap = keymap ?: described, isEnabled = isEnabled) }
        }
        content()
    }
}

@Composable
private fun Regions(isEnabled: Boolean) {
    val regions = LocalFocusRegions.current ?: return
    ShortcutHandler(NavigationActions.NextRegion, isEnabled = isEnabled) { val _ = regions.next() }
    ShortcutHandler(NavigationActions.PreviousRegion, isEnabled = isEnabled) { val _ = regions.previous() }
}

@Composable
private fun MenuKeys(menu: MenuTree, keymap: Keymap, isEnabled: Boolean) {
    val nodes by menu.nodes.collectAsState()
    val entries = startableIn(nodes)
    val actions = entries.mapNotNull(::shortcutOf)
    if (isEnabled && hasEdits(nodes)) EditShortcuts()
    DisposableEffect(keymap, actions) {
        val registration = keymap.register(actions)
        onDispose { registration.close() }
    }
    entries.forEach { node ->
        key(node.id) {
            when (node) {
                is MenuNode.Item -> {
                    node.shortcut?.let { action ->
                        ShortcutHandler(action, isEnabled = isEnabled && node.isEnabled) {
                            val _ = menu.select(node)
                        }
                    }
                }

                is MenuNode.Action -> {
                    node.shortcut?.let { action ->
                        ShortcutHandler(action, isEnabled = isEnabled && node.isEnabled) {
                            val _ = menu.run(node)
                        }
                    }
                }

                is MenuNode.Command, is MenuNode.Group, is MenuNode.Separator -> {}
            }
        }
    }
}

private fun hasEdits(nodes: List<MenuNode>): Boolean = nodes.any { node ->
    when (node) {
        is MenuNode.Command -> node.action in EditActions
        is MenuNode.Group -> hasEdits(node.children)
        is MenuNode.Item, is MenuNode.Action, is MenuNode.Separator -> false
    }
}

private fun startableIn(nodes: List<MenuNode>): List<MenuNode> = nodes.flatMap { node ->
    when (node) {
        is MenuNode.Item, is MenuNode.Action -> listOf(node)
        is MenuNode.Group -> startableIn(node.children)
        is MenuNode.Command, is MenuNode.Separator -> emptyList()
    }
}
