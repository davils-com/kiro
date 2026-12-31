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

import com.davils.kiro.ui.components.menu.MenuEntry
import com.davils.kiro.ui.components.menubar.MenubarOptions

internal class MenubarMenus(all: List<MenubarMenu>, options: MenubarOptions, collapsedLabel: String?) {
    private val reserved: Set<Char> = options.reservedLetters

    private val all: List<MenubarMenu> = letteredOf(all).takeIf { options.hasLetters } ?: all

    val isCollapsed: Boolean = collapsedLabel != null

    val shown: List<MenubarMenu> = collapsedLabel?.let { label -> listOf(collapsedOf(label)) } ?: this.all

    fun menuOf(letter: Char): Int? {
        val found = all.indexOfFirst { menu ->
            val own = menu.letter?.let(menu.label::get)
            menu.isEnabled && own?.uppercaseChar() == letter.uppercaseChar()
        }
        return found.takeIf { index -> index >= 0 }
    }

    private fun letteredOf(menus: List<MenubarMenu>): List<MenubarMenu> {
        val letters = lettersOf(labels = menus.map { menu -> menu.label }, reserved = reserved)
        return menus.mapIndexed { index, menu -> menu.copy(letter = letters[index]) }
    }

    private fun collapsedOf(label: String): MenubarMenu = MenubarMenu(
        key = Collapsed,
        label = label,
        isEnabled = all.any { menu -> menu.isEnabled },
        entries = all.map(::subOf),
        isCollapsed = true,
    )

    private fun subOf(menu: MenubarMenu): MenuEntry.Sub = MenuEntry.Sub(
        identity = menu.key,
        label = menu.label,
        icon = null,
        isEnabled = menu.isEnabled,
        isInset = false,
        entries = menu.entries,
    )

    private object Collapsed
}
