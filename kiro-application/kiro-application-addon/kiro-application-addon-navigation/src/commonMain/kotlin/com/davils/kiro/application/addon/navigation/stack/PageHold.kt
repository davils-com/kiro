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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.route.Destination

/**
 * What a reactive redirect leaves open while it holds the router of a window, as `redirectWhen` describes it: which
 * destinations open, which actions of a menu run and from which entry on the stack may be shown. A shell asks it to
 * show nothing of the pages under a lock page.
 *
 * Immutable and thread-safe. Its `toString` shows counts only.
 *
 * @property entry the entry the redirect opened, or `null` while it is not open yet.
 * @since 1.0.0
 */
public class PageHold internal constructor(
    public val entry: EntryId?,
    private val destinations: Set<Destination<*, *>>,
    private val actions: Set<String>,
) {
    /**
     * Returns whether a page router opens [destination] during the hold.
     *
     * @param destination the destination.
     * @return whether it is allowed.
     * @since 1.0.0
     */
    public fun allows(destination: Destination<*, *>): Boolean = destination in destinations

    /**
     * Returns whether the action of a menu with the id [action] runs during the hold.
     *
     * @param action the id of the action.
     * @return whether it is allowed.
     * @since 1.0.0
     */
    public fun allowsAction(action: String): Boolean = action in actions

    /**
     * Returns the entries of [entries] that may be shown during the hold: the one the redirect opened and those above
     * it. While that one is not in the stack, only the allowed entries on top count.
     *
     * @param entries the entries of the stack of a window, the bottom first.
     * @return the entries that may be shown, the bottom first.
     * @since 1.0.0
     */
    public fun shown(entries: List<Entry>): List<Entry> {
        val index = entries.indexOfFirst { found -> found.id == entry }
        val allowed = entries.takeLastWhile { found -> allows(found.destination) }
        return entries.drop(index.coerceAtLeast(0)).takeIf { index >= 0 } ?: allowed
    }

    /**
     * Compares the entry, the destinations and the actions.
     *
     * @param other the object to compare with.
     * @return whether [other] leaves the same open.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is PageHold &&
        other.entry == entry &&
        other.destinations == destinations &&
        other.actions == actions

    /**
     * Hashes the entry, the destinations and the actions.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(entry, destinations, actions).hashCode()

    /**
     * Shows how many destinations and actions are allowed.
     *
     * @return the hold as text.
     * @since 1.0.0
     */
    override fun toString(): String = "PageHold(destinations=${destinations.size}, actions=${actions.size})"
}
