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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.input.internal.acceleratedOf
import com.davils.kiro.application.addon.navigation.input.internal.acceleratorTextOf
import com.davils.kiro.application.addon.navigation.menu.MenuNode
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.texts.NavigationTexts
import com.davils.kiro.application.addon.navigation.widget.internal.MenuEntries
import com.davils.kiro.application.addon.navigation.widget.internal.PlatformMenubar
import com.davils.kiro.application.addon.navigation.widget.internal.altLetters
import com.davils.kiro.application.addon.navigation.widget.internal.isMenubarNative
import com.davils.kiro.application.addon.navigation.widget.internal.looseOf
import com.davils.kiro.application.addon.navigation.widget.internal.rememberBindings
import com.davils.kiro.application.addon.shortcut.dispatch.LocalKeyClaims
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutRunner
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.shortcutText
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarState
import com.davils.kiro.ui.components.menubar.rememberMenubarState
import com.davils.kiro.ui.core.layer.LocalOpenLayers
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.core.translation.text
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Shows the live [menu] as a menubar: on the desktop through the `WindowMenubar` of the window, which goes to the menu
 * bar of the system on macOS, and elsewhere as a `Menubar` in the window. Each group of the top becomes a menu, nested
 * groups become submenus and separators lines; the items, actions and separators at the top, outside any group, go
 * into a first menu named [looseLabel], where a separator stays when it lies between two of its entries. Each item and
 * action shows its shortcut.
 *
 * Selecting an item navigates through `MenuTree.select` and an action runs through `MenuTree.run`; a disabled item is
 * shown disabled. `NavigationInput` binds the shortcuts. Where the menu bar of macOS draws the menus, it carries out
 * the shortcuts it can show itself, a letter, a digit, an arrow, `Comma` or `Period` with at least one modifier, and
 * the `NavigationInput` around the menubar leaves them to it, so that each shortcut runs once. While a dialog or a
 * sheet, the question of a leave guard or a `KeyCover` lies over the window, that menu bar rests with its
 * shortcuts, apart from the actions with `isAvailableInDialogs`.
 *
 * Where the menubar is drawn, it gives the focus back to the element that had it once the user is done, and no menu
 * gets the letter of a shortcut with Alt. In a title bar it stands in a
 * [com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHostContent], so that its commands act in the window;
 * `menuBar` of the description of the desktop does that for every window.
 *
 * @param menu the menu.
 * @param modifier the modifier of the menubar where it is drawn in the window.
 * @param icons turns the icon keys of the nodes into graphics.
 * @param shortcut the text of a shortcut where the menubar is drawn in the window.
 * @param looseLabel the name of the menu of the items and actions outside any group.
 * @param state the connection of the menubar to the window where it is drawn in the window.
 * @param options how the menubar behaves where it is drawn in the window.
 * @param style the look of the menubar where it is drawn in the window; [menuBarStyle] takes the variant, such as
 *   `MenubarVariant.Plain` in a title bar.
 * @since 1.0.0
 */
@Composable
public fun MenuBar(
    menu: MenuTree,
    modifier: Modifier = Modifier,
    icons: IconResolver = IconResolver.Lucide,
    shortcut: (binding: KeySequence) -> String = { binding -> shortcutText(binding) },
    looseLabel: String = NavigationTexts.menu.loose.text(),
    state: MenubarState = rememberMenubarState(),
    options: MenubarOptions = MenubarOptions(),
    style: MenuBarStyle = menuBarStyle(),
) {
    val nodes by menu.nodes.collectAsState()
    val scope = rememberCoroutineScope()
    val isNative = isMenubarNative()
    val formats = LocalFormats.current
    val runner = rememberShortcutRunner(isFollowing = true)
    val bindingOf = rememberBindings(isNative)
    val text: (KeySequence) -> String? = ::acceleratorTextOf.takeIf { isNative } ?: shortcut
    val entries = MenuEntries(
        menu = menu,
        scope = scope,
        icons = icons,
        formats = formats,
        shortcut = { action -> bindingOf(action)?.let(text) },
        isCovered = isWindowCovered(),
        runner = runner,
    )
    val loose = looseOf(nodes)
    val groups = nodes.filterIsInstance<MenuNode.Group>()
    NativeClaim(isNative = isNative, bindings = acceleratedOf(nodes = nodes, runner = runner, bindingOf = bindingOf))
    val letters = altLetters()
    PlatformMenubar(
        modifier = modifier,
        state = state,
        options = options.copy(reservedLetters = options.reservedLetters + letters),
        style = style.menubar,
        onLeave = { val _ = runner?.requestFocus() },
    ) {
        if (loose.isNotEmpty()) {
            menu(label = looseLabel) { loose.forEach { node -> entries.add(scope = this, node = node) } }
        }
        groups.forEach { group ->
            menu(label = group.label.text(formats)) {
                group.children.forEach { node ->
                    entries.add(
                        scope = this,
                        node = node,
                    )
                }
            }
        }
    }
}

@OptIn(DavilsInternal::class)
@Composable
@ReadOnlyComposable
internal fun isWindowCovered(): Boolean {
    val isClaimed = LocalKeyClaims.current?.isCovered == true
    return isClaimed || LocalOpenLayers.current?.isBlocked == true
}

@Composable
private fun NativeClaim(isNative: Boolean, bindings: Set<KeySequence>) {
    val claimed = LocalKeyClaims.current
    val owner = remember { Any() }
    val owned = bindings.takeIf { isNative }.orEmpty()
    DisposableEffect(claimed, owned) {
        claimed?.claim(owner = owner, bindings = owned)
        onDispose { claimed?.release(owner) }
    }
}
