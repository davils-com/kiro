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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.workspace.area

import com.davils.kiro.application.addon.navigation.texts.NavigationTexts
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.sequence
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * What the keyboard starts in a [WorkspaceArea]. The addon `Shortcuts` shows these actions as soon as a kind of window
 * has a workspace, and changes their keys like those of the application.
 *
 * @since 1.0.0
 */
public object WorkspaceActions {
    /**
     * Closes the tab in front, `navigation.view.close`: Command+W on Apple platforms, Control+W and Control+F4
     * elsewhere.
     *
     * @since 1.0.0
     */
    public val Close: ShortcutAction =
        shortcutAction(id = "navigation.view.close", title = NavigationTexts.workspace.close) {
            binding(shortcut("W", KeyModifier.Primary))
            binding(shortcut("F4", KeyModifier.Control))
            apple(shortcut("W", KeyModifier.Primary))
        }

    /**
     * Shows the next tab of the group, `navigation.view.next`: Control+Tab and Control+Page Down.
     *
     * @since 1.0.0
     */
    public val Next: ShortcutAction =
        shortcutAction(id = "navigation.view.next", title = NavigationTexts.workspace.next) {
            binding(shortcut("Tab", KeyModifier.Control))
            binding(shortcut("PageDown", KeyModifier.Control))
        }

    /**
     * Shows the previous tab of the group, `navigation.view.previous`: Control+Shift+Tab and Control+Page Up.
     *
     * @since 1.0.0
     */
    public val Previous: ShortcutAction =
        shortcutAction(id = "navigation.view.previous", title = NavigationTexts.workspace.previous) {
            binding(shortcut("Tab", KeyModifier.Control, KeyModifier.Shift))
            binding(shortcut("PageUp", KeyModifier.Control))
        }

    /**
     * Puts the tab in front into a group of its own beside the others, `navigation.view.beside`: Command+K and then
     * Right on Apple platforms, Control+K and then Right elsewhere.
     *
     * @since 1.0.0
     */
    public val Beside: ShortcutAction =
        shortcutAction(id = "navigation.view.beside", title = NavigationTexts.workspace.beside) {
            binding(sequence(shortcut("K", KeyModifier.Primary), shortcut("Right")))
        }

    /**
     * Puts the tab in front into a group of its own below the others, `navigation.view.below`: Command+K and then Down
     * on Apple platforms, Control+K and then Down elsewhere.
     *
     * @since 1.0.0
     */
    public val Below: ShortcutAction =
        shortcutAction(id = "navigation.view.below", title = NavigationTexts.workspace.below) {
            binding(sequence(shortcut("K", KeyModifier.Primary), shortcut("Down")))
        }

    /**
     * Opens the tab in front in a window of its own, `navigation.view.detach`: Command+K and then O on Apple platforms,
     * Control+K and then O elsewhere.
     *
     * @since 1.0.0
     */
    public val Detach: ShortcutAction =
        shortcutAction(id = "navigation.view.detach", title = NavigationTexts.workspace.detach) {
            binding(sequence(shortcut("K", KeyModifier.Primary), shortcut("O")))
        }

    /**
     * Brings every view of the window back into the window of the owner, `navigation.view.attach`: Command+K and then I
     * on Apple platforms, Control+K and then I elsewhere.
     *
     * @since 1.0.0
     */
    public val Attach: ShortcutAction =
        shortcutAction(id = "navigation.view.attach", title = NavigationTexts.workspace.attach) {
            binding(sequence(shortcut("K", KeyModifier.Primary), shortcut("I")))
        }

    /**
     * Hides every open tool window, `navigation.view.tools`: Command+Shift+F12 on Apple platforms, Control+Shift+F12
     * elsewhere.
     *
     * @since 1.0.0
     */
    public val HideTools: ShortcutAction =
        shortcutAction(id = "navigation.view.tools", title = NavigationTexts.workspace.hide) {
            binding(shortcut("F12", KeyModifier.Primary, KeyModifier.Shift))
        }

    internal val ALL: List<ShortcutAction> =
        listOf(Close, Next, Previous, Beside, Below, Detach, Attach, HideTools).immutableList()
}
