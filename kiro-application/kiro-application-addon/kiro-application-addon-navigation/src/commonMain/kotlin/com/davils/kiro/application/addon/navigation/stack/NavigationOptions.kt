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

/**
 * How a navigation changes the stack, as [NavigationOptionsBuilder] describes it.
 *
 * Immutable.
 *
 * @property launch the launch mode; [Launch.Push] by default.
 * @property popUpTo what is closed first, or `null` for nothing.
 * @since 1.0.0
 */
public class NavigationOptions(public val launch: Launch = Launch.Push, public val popUpTo: PopUpTo? = null) {
    /**
     * Compares the launch mode and the pop.
     *
     * @param other the object to compare with.
     * @return whether [other] has the same options.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is NavigationOptions && other.launch == launch && other.popUpTo == popUpTo

    /**
     * Hashes the launch mode and the pop.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = launch.hashCode() * HASH_FACTOR + popUpTo.hashCode()

    /**
     * Shows the launch mode and the pop.
     *
     * @return the options as text.
     * @since 1.0.0
     */
    override fun toString(): String = "NavigationOptions(launch=$launch, popUpTo=${popUpTo ?: "none"})"

    /**
     * The default options.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val HASH_FACTOR: Int = 31

        /**
         * Pushes a new entry and closes nothing.
         *
         * @since 1.0.0
         */
        public val DEFAULT: NavigationOptions = NavigationOptions()
    }
}
