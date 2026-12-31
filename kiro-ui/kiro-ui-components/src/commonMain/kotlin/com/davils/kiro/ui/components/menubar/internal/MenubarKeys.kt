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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.menu.MenuKeys
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.roving.rovingMoveOf
import com.davils.kiro.ui.components.primitive.roving.rovingTarget

private val openKeys: Set<Key> = setOf(Key.DirectionDown, Key.Enter, Key.NumPadEnter, Key.Spacebar)

internal class MenubarKeys(private val bar: MenubarNavigator, private val isReversed: Boolean) {
    private val menus: List<MenubarMenu> get() = bar.menus.shown

    fun handle(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return inMenu(event)
        bar.press()
        return inMenu(event) || (!event.isChord && inBar(event))
    }

    private fun inBar(event: KeyEvent): Boolean =
        across(event.key) || opening(event.key) || leaving(event.key) || lettered(event)

    private fun inMenu(event: KeyEvent): Boolean {
        val index = bar.open ?: return false
        val keys = MenuKeys(
            controller = bar.controllers[index],
            isReversed = isReversed,
            onCloseAll = bar::leave,
            onCloseSelf = null,
        )
        return keys.handle(event)
    }

    private fun across(key: Key): Boolean {
        val move = rovingMoveOf(
            key = key,
            orientation = Orientation.Horizontal,
            isReversed = isReversed,
        ) ?: return false
        val current = bar.open ?: bar.focused ?: 0
        val target = rovingTarget(move = move, current = current, isEnabled = menus.map { menu -> menu.isEnabled })
        target?.let(bar::moveTo)
        return target != null
    }

    private fun opening(key: Key): Boolean {
        val index = bar.focused?.takeIf { key in openKeys && bar.open == null } ?: return false
        bar.openFirst(index)
        bar.controllers[index].press.press(key = key, target = null)
        return true
    }

    private fun leaving(key: Key): Boolean {
        if (key != Key.Escape) return false
        val isOpen = bar.open != null
        if (isOpen) bar.close()
        return isOpen || bar.isLeft()
    }

    private fun lettered(event: KeyEvent): Boolean {
        val letter = letterOf(event)?.takeIf { bar.open == null } ?: return false
        return bar.openLetter(letter)
    }
}
