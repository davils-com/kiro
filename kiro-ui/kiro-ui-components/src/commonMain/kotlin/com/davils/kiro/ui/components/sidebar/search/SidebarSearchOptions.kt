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

package com.davils.kiro.ui.components.sidebar.search

import androidx.compose.runtime.Immutable

/**
 * How a search of a sidebar finds and shows its hits.
 *
 * @param T the type of the values of the hits.
 * @property limit the most hits that are shown at once, at least one.
 * @property filter decides which hits match what is typed.
 * @property placeholder the text shown while the field is empty, which names the field, or `null` for the one of Kiro.
 * @property emptyText the text shown when nothing matches, or `null` for the one of Kiro.
 * @since 1.0.0
 */
@Immutable
public class SidebarSearchOptions<T>(
    public val limit: Int = DEFAULT_LIMIT,
    public val filter: SidebarSearchFilter<T> = SidebarSearchFilter.ranked(),
    public val placeholder: String? = null,
    public val emptyText: String? = null,
) {
    init {
        require(limit > 0) { "A search shows at least one hit" }
    }

    /**
     * Returns a copy of this [SidebarSearchOptions] with the given values replaced and every other value kept.
     *
     * @param limit the new value of [limit].
     * @param filter the new value of [filter].
     * @param placeholder the new value of [placeholder].
     * @param emptyText the new value of [emptyText].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        limit: Int = this.limit,
        filter: SidebarSearchFilter<T> = this.filter,
        placeholder: String? = this.placeholder,
        emptyText: String? = this.emptyText,
    ): SidebarSearchOptions<T> = SidebarSearchOptions(
        limit = limit,
        filter = filter,
        placeholder = placeholder,
        emptyText = emptyText,
    )

    override fun equals(other: Any?): Boolean = other is SidebarSearchOptions<*> && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SidebarSearchOptions(limit=$limit)"

    private fun values(): List<Any?> = listOf(limit, filter, placeholder, emptyText)

    /**
     * Holds the defaults of a search.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The most hits that are shown at once by default.
         *
         * @since 1.0.0
         */
        public const val DEFAULT_LIMIT: Int = 10
    }
}
