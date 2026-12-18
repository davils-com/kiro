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
 * Closes the entries above the topmost entry of [destination] before a navigation, and that entry as well when
 * [isInclusive]. Nothing is closed when the stack holds no entry of [destination].
 *
 * Immutable.
 *
 * @property destination the destination to pop up to.
 * @property isInclusive whether the entry of [destination] is closed too.
 * @since 1.0.0
 */
public class PopUpTo(public val destination: Destination<*, *>, public val isInclusive: Boolean = false) {
    /**
     * Compares the destination and whether it is inclusive.
     *
     * @param other the object to compare with.
     * @return whether [other] pops up to the same destination in the same way.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is PopUpTo && other.destination === destination && other.isInclusive == isInclusive

    /**
     * Hashes the destination and whether it is inclusive.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = destination.hashCode() * HASH_FACTOR + isInclusive.hashCode()

    /**
     * Shows the id of the destination and whether it is inclusive.
     *
     * @return the option as text.
     * @since 1.0.0
     */
    override fun toString(): String = "PopUpTo(${destination.id}, isInclusive=$isInclusive)"

    private companion object {
        const val HASH_FACTOR: Int = 31
    }
}
