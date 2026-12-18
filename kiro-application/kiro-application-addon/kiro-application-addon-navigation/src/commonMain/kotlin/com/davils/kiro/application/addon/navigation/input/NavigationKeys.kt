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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.application.addon.navigation.input.internal.ClaimedShortcuts
import com.davils.kiro.application.addon.navigation.input.internal.isApplePlatform
import com.davils.kiro.application.addon.navigation.input.internal.keyOf
import com.davils.kiro.application.addon.navigation.menu.KeyModifier
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.menu.Shortcut
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The keyboard shortcuts of a window: Alt+Left and the primary modifier with `[` go back in [pages], Alt+Right and the
 * primary modifier with `]` go forward, and the shortcut of every enabled item and every action of [menus] selects or
 * runs it. The primary modifier is Command on Apple platforms and Control elsewhere; a shortcut matches only with
 * exactly its modifiers pressed. The function keys `F13` to `F24` are bound on the desktop only, because Compose
 * delivers them in the browser as an unknown key. A shortcut that the menu bar of macOS carries out for a `MenuBar`
 * inside the same `NavigationInput` is left to that menu bar.
 *
 * [NavigationInput] applies it to its content; a window host can also hand its key events to [handle] directly, so
 * that the shortcuts work while nothing in the window has the focus.
 *
 * Use it on the thread of the user interface.
 *
 * @property pages the page router the history keys act on.
 * @param menus the menus whose shortcuts are bound.
 * @param scope the scope the navigations of the keys run in.
 * @param claimed the shortcuts that a menu bar of the system carries out itself.
 * @since 1.0.0
 */
public class NavigationKeys internal constructor(
    public val pages: PageRouter,
    menus: List<MenuTree>,
    private val scope: CoroutineScope,
    private val claimed: ClaimedShortcuts,
) {
    private val isApple: Boolean = isApplePlatform()

    /**
     * The menus whose shortcuts are bound.
     *
     * @since 1.0.0
     */
    public val menus: List<MenuTree> = menus.toList()

    /**
     * Binds the history keys of [pages] and the shortcuts of [menus].
     *
     * @param pages the page router the history keys act on.
     * @param menus the menus whose shortcuts are bound.
     * @param scope the scope the navigations of the keys run in.
     * @since 1.0.0
     */
    public constructor(pages: PageRouter, menus: List<MenuTree>, scope: CoroutineScope) : this(
        pages = pages,
        menus = menus,
        scope = scope,
        claimed = ClaimedShortcuts(),
    )

    /**
     * Handles [event]: a key press that matches a shortcut launches its navigation in the scope and is consumed.
     *
     * @param event the key event.
     * @return whether the event matched a shortcut.
     * @since 1.0.0
     */
    public fun handle(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        val pressed = pressedOf(event)
        val command = historyOf(key = event.key, pressed = pressed) ?: menuOf(key = event.key, pressed = pressed)
        command?.let { found -> scope.launch { found() } }
        return command != null
    }

    override fun toString(): String = "NavigationKeys(menus=${menus.size})"

    private fun historyOf(key: Key, pressed: Set<KeyModifier>): (suspend () -> Unit)? {
        val primary = setOf(KeyModifier.Meta.takeIf { isApple } ?: KeyModifier.Control)
        val alt = setOf(KeyModifier.Alt)
        val isAltBack = key == Key.DirectionLeft && pressed == alt
        val isPrimaryBack = key == Key.LeftBracket && pressed == primary
        val isAltForward = key == Key.DirectionRight && pressed == alt
        val isPrimaryForward = key == Key.RightBracket && pressed == primary
        val isBack = isAltBack || isPrimaryBack
        val isForward = isAltForward || isPrimaryForward
        val back = suspend { val _ = pages.back() }.takeIf { isBack }
        val forward = suspend { val _ = pages.forward() }.takeIf { isForward }
        return back ?: forward
    }

    private fun menuOf(key: Key, pressed: Set<KeyModifier>): (suspend () -> Unit)? =
        menus.firstNotNullOfOrNull { menu ->
            commandOf(menu = menu, nodes = menu.nodes.value, key = key, pressed = pressed)
        }

    private fun commandOf(
        menu: MenuTree,
        nodes: List<MenuNode>,
        key: Key,
        pressed: Set<KeyModifier>,
    ): (suspend () -> Unit)? = nodes.firstNotNullOfOrNull { node ->
        when (node) {
            is MenuNode.Item -> {
                val isMatch = node.isEnabled && matches(shortcut = node.shortcut, key = key, pressed = pressed)
                suspend { val _ = menu.select(node) }.takeIf { isMatch }
            }

            is MenuNode.Action -> {
                val isMatch = matches(shortcut = node.shortcut, key = key, pressed = pressed)
                suspend { val _ = menu.run(node) }.takeIf { isMatch }
            }

            is MenuNode.Group -> {
                commandOf(menu = menu, nodes = node.children, key = key, pressed = pressed)
            }

            is MenuNode.Separator -> {
                null
            }
        }
    }

    private fun matches(shortcut: Shortcut?, key: Key, pressed: Set<KeyModifier>): Boolean {
        val found = shortcut?.takeUnless { candidate -> candidate in claimed } ?: return false
        val isKey = keyOf(found.key) == key
        return isKey && physicalOf(modifiers = found.modifiers, isApple = isApple) == pressed
    }

    private fun pressedOf(event: KeyEvent): Set<KeyModifier> {
        val pressed = listOf(
            KeyModifier.Control to event.isCtrlPressed,
            KeyModifier.Alt to event.isAltPressed,
            KeyModifier.Shift to event.isShiftPressed,
            KeyModifier.Meta to event.isMetaPressed,
        )
        val held = pressed.filter { [_, isPressed] -> isPressed }
        return held.mapTo(LinkedHashSet()) { [modifier, _] -> modifier }
    }
}
