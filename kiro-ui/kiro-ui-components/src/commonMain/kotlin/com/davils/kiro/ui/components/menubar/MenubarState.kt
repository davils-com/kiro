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

package com.davils.kiro.ui.components.menubar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.menubar.internal.AltPress
import com.davils.kiro.ui.components.menubar.internal.MenubarControls

/**
 * The connection between a [Menubar] and the window it stands in: it tells whether the user works in the menubar, moves
 * the focus into it and out of it, and takes the keys that reach the window through [menubarKeys].
 *
 * Create it with [rememberMenubarState]. It serves one menubar at a time and does nothing while none shows it.
 *
 * @since 1.0.0
 */
@Stable
public class MenubarState internal constructor() {
    internal val alt: AltPress = AltPress()

    internal var controls: MenubarControls? = null

    /**
     * Whether the user works in the menubar: a menu is open or the keyboard was moved into it.
     *
     * @since 1.0.0
     */
    public var isActive: Boolean by mutableStateOf(false)
        internal set

    internal var isByKeyboard: Boolean by mutableStateOf(false)

    /**
     * Whether the letters that open the menus are shown: while Alt is held and while the user works in the menubar with
     * the keyboard. A menu that was opened with the mouse shows them from the first key on.
     *
     * @since 1.0.0
     */
    public val areLettersShown: Boolean get() = alt.isHeld || (isActive && isByKeyboard)

    /**
     * Moves the focus to the first menu without opening it.
     *
     * @return whether a menubar is shown that has a menu to go to.
     * @since 1.0.0
     */
    public fun enter(): Boolean = controls?.enter() == true

    /**
     * Closes the menus and ends the work in the menubar, which then gives the focus back.
     *
     * @since 1.0.0
     */
    public fun leave() {
        controls?.leave()
    }

    internal fun rest() {
        alt.forget()
        leave()
    }

    /**
     * Shows whether the user works in the menubar.
     *
     * @return the state as text.
     * @since 1.0.0
     */
    override fun toString(): String = "MenubarState(isActive=$isActive)"
}

/**
 * Remembers a [MenubarState].
 *
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberMenubarState(): MenubarState = remember { MenubarState() }
