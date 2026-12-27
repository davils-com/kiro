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

package com.davils.kiro.application.addon.navigation.input

import com.davils.kiro.application.addon.navigation.texts.NavigationTexts
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * What the keyboard starts in every window of the navigation. The addon `Shortcuts` shows these actions and changes
 * their keys like those of the application.
 *
 * @since 1.0.0
 */
public object NavigationActions {
    /**
     * Goes back, `navigation.back`: Command+`[` on Apple platforms, Alt+Left and Control+`[` elsewhere.
     *
     * @since 1.0.0
     */
    public val Back: ShortcutAction = shortcutAction(id = "navigation.back", title = NavigationTexts.history.back) {
        binding(shortcut("Left", KeyModifier.Alt))
        binding(shortcut("LeftBracket", KeyModifier.Primary))
        apple(shortcut("LeftBracket", KeyModifier.Primary))
    }

    /**
     * Goes forward, `navigation.forward`: Command+`]` on Apple platforms, Alt+Right and Control+`]` elsewhere.
     *
     * @since 1.0.0
     */
    public val Forward: ShortcutAction =
        shortcutAction(id = "navigation.forward", title = NavigationTexts.history.forward) {
            binding(shortcut("Right", KeyModifier.Alt))
            binding(shortcut("RightBracket", KeyModifier.Primary))
            apple(shortcut("RightBracket", KeyModifier.Primary))
        }

    /**
     * Moves the focus to the next region of the window, such as from the sidebar to the content,
     * `navigation.region.next`: F6.
     *
     * @since 1.0.0
     */
    public val NextRegion: ShortcutAction =
        shortcutAction(id = "navigation.region.next", title = NavigationTexts.region.next) {
            binding(shortcut("F6"))
            isPreemptive = true
        }

    /**
     * Moves the focus to the previous region of the window, `navigation.region.previous`: Shift+F6.
     *
     * @since 1.0.0
     */
    public val PreviousRegion: ShortcutAction =
        shortcutAction(id = "navigation.region.previous", title = NavigationTexts.region.previous) {
            binding(shortcut("F6", KeyModifier.Shift))
            isPreemptive = true
        }

    internal val ALL: List<ShortcutAction> = listOf(Back, Forward, NextRegion, PreviousRegion).immutableList()
}
