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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.internal.Names
import com.davils.kiro.application.addon.navigation.menu.internal.MenuEntry
import com.davils.kiro.application.addon.navigation.menu.internal.entriesIn
import com.davils.kiro.application.addon.navigation.menu.internal.withoutSections
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The description of a menu, made with [menu]: its entries in order, before roles, the window and the badges make it
 * a live [MenuTree].
 *
 * Several descriptions with the same key, such as those that addons contribute, are shown as one menu, in the order
 * they were installed.
 *
 * @property key the key.
 * @since 1.0.0
 */
public class Menu internal constructor(public val key: MenuKey, entries: List<MenuEntry>) : Validatable {
    internal val entries: List<MenuEntry> = entries.immutableList()

    /**
     * Checks the description against the rules and limits of a menu.
     *
     * @since 1.0.0
     */
    override fun ValidationScope.validate() {
        if (!Names.DESTINATION.matches(key.id)) {
            fail(
                ::key,
                "must be a dotted name in lower case",
                ViolationCodes.INVALID_ID,
            )
        }
        val all = flattened(entries)
        val hasTooMany = all.size > Limits.MAX_MENU_ENTRIES
        if (hasTooMany) fail("must hold at most ${Limits.MAX_MENU_ENTRIES} entries", ViolationCodes.TOO_MANY)
        val isTooDeep = depthOf(entries) > Limits.MAX_MENU_DEPTH
        if (isTooDeep) fail("must nest at most ${Limits.MAX_MENU_DEPTH} levels", ViolationCodes.MENU_TOO_DEEP)
        validateEntries(all)
        validateGroups(all.filterIsInstance<MenuEntry.Group>())
        validateSections(all.filterIsInstance<MenuEntry.Section>())
        validateActions(all.filterIsInstance<MenuEntry.Action>())
        validateItems(all.filterIsInstance<MenuEntry.Item>())
        validateShortcuts(all.mapNotNull { entry -> entry.shortcut })
    }

    /**
     * Shows the key and the count of the entries, never a label.
     *
     * @return the menu as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Menu(${key.id}, entries=${entries.size})"

    private fun ValidationScope.validateEntries(all: List<MenuEntry>) {
        val hasRoutes = all.filterIsInstance<MenuEntry.Item>().all { item -> item.route != null }
        if (!hasRoutes) {
            fail(
                "must give the route of a destination with parameters",
                ViolationCodes.MENU_ITEM_NEEDS_ROUTE,
            )
        }
        val labels = all.mapNotNull { entry -> entry.label?.literal }
        val areLabelsValid = labels.all { label -> label.isNotBlank() && label.length <= Limits.MAX_TITLE_LENGTH }
        if (!areLabelsValid) {
            fail("must label with at most ${Limits.MAX_TITLE_LENGTH} characters", ViolationCodes.INVALID_LABEL)
        }
        val icons = all.mapNotNull { entry -> entry.icon }
        val areIconsValid = icons.all { icon -> Names.DESTINATION.matches(icon.name) }
        if (!areIconsValid) fail("must name icons as dotted names in lower case", ViolationCodes.INVALID_ICON)
    }

    private fun ValidationScope.validateGroups(groups: List<MenuEntry.Group>) {
        val areIdsValid = groups.mapNotNull { group -> group.id }.all { id -> Names.DESTINATION.matches(id) }
        if (!areIdsValid) fail("must name groups as dotted names in lower case", ViolationCodes.INVALID_ID)
        val areMinimumsValid = groups.all { group -> group.minimum in 1..Limits.MAX_MENU_ENTRIES }
        if (!areMinimumsValid) {
            fail("must show groups from 1 to ${Limits.MAX_MENU_ENTRIES} entries on", ViolationCodes.INVALID_MINIMUM)
        }
    }

    private fun ValidationScope.validateSections(sections: List<MenuEntry.Section>) {
        val areIdsValid = sections.all { section -> Names.DESTINATION.matches(section.id) }
        if (!areIdsValid) fail("must name sections as dotted names in lower case", ViolationCodes.INVALID_ID)
    }

    private fun ValidationScope.validateItems(items: List<MenuEntry.Item>) {
        val areIdsValid = items.mapNotNull { item -> item.id }.all { id -> Names.DESTINATION.matches(id) }
        if (!areIdsValid) fail("must name items as dotted names in lower case", ViolationCodes.INVALID_ID)
        val keyed = items.filter { item -> item.isExact && item.shortcut != null }
        val names: List<Any?> = keyed.map { item -> item.id ?: item.route?.run { this::class } }
        val isUnique = names.size == names.toSet().size
        if (!isUnique) fail("must name items with a shortcut for routes of one class", ViolationCodes.DUPLICATE_ACTION)
    }

    private fun ValidationScope.validateActions(actions: List<MenuEntry.Action>) {
        val areIdsValid = actions.all { action -> Names.DESTINATION.matches(action.id) }
        if (!areIdsValid) fail("must name actions as dotted names in lower case", ViolationCodes.INVALID_ID)
        val ids = actions.map { action -> action.id }
        val isUnique = ids.size == ids.toSet().size
        if (!isUnique) fail("must name every action once", ViolationCodes.DUPLICATE_ACTION)
        val areGlobal = actions.all { action -> action.described?.context == null }
        if (!areGlobal) fail("must show actions of the whole application", ViolationCodes.INVALID_SHORTCUT)
        val roles = actions.flatMap { action -> action.roles }
        val hasTooManyRoles = actions.any { action -> action.roles.size > Limits.MAX_ROLES }
        if (hasTooManyRoles) fail("must require at most ${Limits.MAX_ROLES} roles", ViolationCodes.TOO_MANY)
        val areRolesValid = roles.all { role -> Names.isRole(role) }
        if (!areRolesValid) fail("must require roles without whitespace", ViolationCodes.INVALID_ROLE)
    }

    private fun ValidationScope.validateShortcuts(shortcuts: List<Shortcut>) {
        val areValid = shortcuts.all { shortcut -> shortcut.isGlobal }
        if (!areValid) fail("must bind shortcuts to known keys that type no text", ViolationCodes.INVALID_SHORTCUT)
        val isUnique = shortcuts.size == shortcuts.toSet().size
        if (!isUnique) fail("must bind every shortcut once", ViolationCodes.DUPLICATE_SHORTCUT)
    }

    internal companion object {
        fun flattened(entries: List<MenuEntry>): List<MenuEntry> = entries.flatMap { entry ->
            listOf(entry) + flattened(entriesIn(entry))
        }

        fun depthOf(entries: List<MenuEntry>): Int {
            val groups = withoutSections(entries).filterIsInstance<MenuEntry.Group>()
            val deepest = groups.maxOfOrNull { group -> depthOf(group.entries) } ?: 0
            return deepest + 1
        }
    }
}
