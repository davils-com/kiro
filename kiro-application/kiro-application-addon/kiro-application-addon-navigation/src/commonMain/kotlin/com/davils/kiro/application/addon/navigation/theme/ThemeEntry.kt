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

package com.davils.kiro.application.addon.navigation.theme

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.core.scheme.ColorScheme

/**
 * A theme somebody can choose.
 *
 * @property id the id under which the appearance names it, such as `night-meadow`.
 * @property scheme its colors and its name.
 * @property origin where it comes from.
 * @throws IllegalArgumentException if [id] is not valid.
 * @since 1.0.0
 */
@Immutable
public class ThemeEntry(public val id: String, public val scheme: ColorScheme, public val origin: ThemeOrigin) {
    init {
        require(isIdValid(id)) { "The id of a theme consists of lower-case letters, digits, dots and hyphens" }
    }

    /**
     * Whether the user may change it.
     *
     * @since 1.0.0
     */
    public val isOwn: Boolean get() = origin == ThemeOrigin.User

    override fun equals(other: Any?): Boolean = other is ThemeEntry && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ThemeEntry($id, $origin)"

    private fun values(): List<Any> = listOf(id, scheme, origin)

    /**
     * The rule for an id.
     *
     * @since 1.0.0
     */
    public companion object {
        private val ID: Regex = Regex("[a-z0-9][a-z0-9.-]{0,127}")

        /**
         * Returns whether a theme can have an id.
         *
         * @param id the id.
         * @return whether it consists of at most 128 lower-case letters, digits, dots and hyphens.
         * @since 1.0.0
         */
        public fun isIdValid(id: String): Boolean = ID.matches(id)
    }
}
