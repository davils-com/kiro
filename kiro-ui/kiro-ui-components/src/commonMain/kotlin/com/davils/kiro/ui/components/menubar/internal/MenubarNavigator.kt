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

package com.davils.kiro.ui.components.menubar.internal

import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import com.davils.kiro.ui.components.menu.MenuController
import com.davils.kiro.ui.components.menu.highlightAfter
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarState
import com.davils.kiro.ui.components.primitive.roving.RovingMove

internal class MenubarNavigator(
    val menus: MenubarMenus,
    val controllers: List<MenuController>,
    private val places: MenubarPlaces,
    private val requesters: List<FocusRequester>,
    private val state: MenubarState,
    override val options: MenubarOptions,
    private val onLeave: () -> Unit,
) : MenubarControls {
    val open: Int? get() = places.open

    val focused: Int? get() = places.focused

    override fun enter(): Boolean {
        press()
        val first = menus.shown.indexOfFirst { menu -> menu.isEnabled }
        val isEntered = first >= 0 && focus(first)
        if (isEntered) state.isActive = true
        return isEntered
    }

    override fun leave() {
        val _ = isLeft()
    }

    override fun openLetter(letter: Char): Boolean {
        val found = menus.menuOf(letter) ?: return false
        press()
        val shown = found.takeUnless { menus.isCollapsed } ?: 0
        val _ = focus(shown)
        openFirst(shown)
        if (menus.isCollapsed) {
            controllers[shown].highlighted = found
            controllers[shown].open(found)
            controllers[shown].enter()
        }
        return true
    }

    fun isLeft(): Boolean {
        places.open = null
        val isLeaving = state.isActive
        state.isActive = false
        if (isLeaving) onLeave()
        return isLeaving
    }

    fun show(index: Int) {
        if (index != places.open) controllers[index].reset()
        places.open = index
        state.isActive = true
    }

    fun openFirst(index: Int) {
        show(index)
        controllers[index].highlighted = highlightAfter(
            entries = menus.shown[index].entries,
            current = null,
            move = RovingMove.First,
        )
    }

    fun toggle(index: Int) {
        if (index == places.open) return leave()
        state.isByKeyboard = false
        places.isHoverShown = true
        show(index)
    }

    fun press() {
        state.isByKeyboard = true
        places.isHoverShown = false
    }

    fun close() {
        places.open = null
    }

    fun switchTo(index: Int) {
        if (places.open != null && menus.shown[index].isEnabled) show(index)
    }

    fun moveTo(index: Int) {
        val isOpen = places.open != null
        places.focused = index
        if (isOpen) show(index)
    }

    private fun focus(index: Int): Boolean = requesters[index].requestFocus(FocusDirection.Enter)
}
