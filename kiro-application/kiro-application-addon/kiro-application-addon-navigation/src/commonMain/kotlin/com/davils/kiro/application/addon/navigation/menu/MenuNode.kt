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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kiro.application.addon.navigation.menu.internal.MenuEntry
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.translation.core.message.Message

/**
 * An entry of a live [MenuTree] as the user interface shows it now: only what the principal may see, with its active
 * state and its badge.
 *
 * @since 1.0.0
 */
public sealed interface MenuNode {
    /**
     * The id of the entry: its position in the menu, such as `2.0`, or the id of a group that has one. It is stable
     * while the menu is shown; that of a named group and of what it holds does not depend on the entries before it.
     *
     * @since 1.0.0
     */
    public val id: String

    /**
     * An item that navigates to a destination when it is selected through [MenuTree.select].
     *
     * @property label the label.
     * @property icon the icon.
     * @property badge the badge now.
     * @property shortcut what its keys start, or null when it has no keys; the keymap knows them.
     * @property isActive whether the window shows the destination of the item as its top page.
     * @property isEnabled whether the window may show the destination of the item.
     * @property route the route the item opens, or null while its destination is unknown.
     * @since 1.0.0
     */
    public class Item internal constructor(
        override val id: String,
        public val label: Message,
        public val icon: IconKey?,
        public val badge: Badge?,
        public val shortcut: ShortcutAction?,
        public val isActive: Boolean,
        public val isEnabled: Boolean,
        public val route: Route?,
        entry: MenuEntry.Item,
    ) : MenuNode {
        internal val entry: MenuEntry.Item = entry

        /**
         * Shows the id and the state, never the label.
         *
         * @return the item as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Item($id, active=$isActive, enabled=$isEnabled)"
    }

    /**
     * A group of entries with at least one visible entry.
     *
     * @property label the label.
     * @property icon the icon.
     * @property children the visible entries.
     * @property isActive whether one of its items is active.
     * @property isInitiallyOpen whether a widget shows it open at first, or `null` for the default of the widget.
     * @since 1.0.0
     */
    public class Group internal constructor(
        override val id: String,
        public val label: Message,
        public val icon: IconKey?,
        public val children: List<MenuNode>,
        public val isActive: Boolean,
        public val isInitiallyOpen: Boolean?,
    ) : MenuNode {
        /**
         * Shows the id, the count of the children and the state, never the label.
         *
         * @return the group as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Group($id, children=${children.size}, active=$isActive)"
    }

    /**
     * A separator between two visible entries.
     *
     * @since 1.0.0
     */
    public class Separator internal constructor(override val id: String) : MenuNode {
        /**
         * Shows the id.
         *
         * @return the separator as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Separator($id)"
    }

    /**
     * An action that runs its code when it is selected through [MenuTree.run].
     *
     * @property name the id the action was declared with.
     * @property label the label.
     * @property icon the icon.
     * @property shortcut what its keys start, or null when it has no keys; the keymap knows them.
     * @property isEnabled whether the action can be chosen now.
     * @property mark how a menu shows that the entry is on, or `null` for an action that is neither on nor off. A
     *   widget without marks shows the entry as a plain one.
     * @property isOn whether the entry is on now; `false` without a [mark].
     * @since 1.0.0
     */
    public class Action internal constructor(
        override val id: String,
        public val name: String,
        public val label: Message,
        public val icon: IconKey?,
        public val shortcut: ShortcutAction?,
        public val isEnabled: Boolean,
        public val mark: MenuMark?,
        public val isOn: Boolean,
        entry: MenuEntry.Action,
    ) : MenuNode {
        internal val entry: MenuEntry.Action = entry

        /**
         * Shows the id, the name and the state, never the label.
         *
         * @return the action as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Action($id, $name, enabled=$isEnabled, on=$isOn)"
    }

    /**
     * An entry that starts what handles an action of the keyboard in the window. A widget starts it with a
     * [com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner], which also tells whether something handles
     * it now.
     *
     * @property action the action of the keyboard.
     * @property label the label.
     * @property icon the icon.
     * @property mark how a menu shows that the entry is on, or `null` for a command that is neither on nor off.
     * @property isOn whether the entry is on now; `false` without a [mark].
     * @since 1.0.0
     */
    public class Command internal constructor(
        override val id: String,
        public val action: ShortcutAction,
        public val label: Message,
        public val icon: IconKey?,
        public val mark: MenuMark?,
        public val isOn: Boolean,
    ) : MenuNode {
        /**
         * Shows the id, the action and the state, never the label.
         *
         * @return the command as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Command($id, ${action.id}, on=$isOn)"
    }
}
