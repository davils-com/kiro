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

import com.davils.kiro.translation.core.search.TextSearch

/**
 * Decides which hits a search of a sidebar shows for what is typed, and in which order.
 *
 * @param T the type of the values of the hits.
 * @since 1.0.0
 */
public fun interface SidebarSearchFilter<T> {
    /**
     * Returns the hits that match a query, the best first.
     *
     * @param query the typed text.
     * @param hits all hits.
     * @return the hits that match.
     * @since 1.0.0
     */
    public fun matching(query: String, hits: List<SidebarSearchHit<T>>): List<SidebarSearchHit<T>>

    /**
     * Holds the filters that come with Kiro.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Returns a filter that finds the label and the keywords as [TextSearch] does: neither case nor accents
         * count, and the whole text comes before its start, the start of a word and any other place.
         *
         * @param T the type of the values of the hits.
         * @return the filter.
         * @since 1.0.0
         */
        public fun <T> ranked(): SidebarSearchFilter<T> = SidebarSearchFilter { query, hits ->
            TextSearch(query).rank(hits) { hit -> hit.keywords + hit.label }
        }

        /**
         * Returns a filter that keeps all hits as they are, for a caller that has searched already.
         *
         * @param T the type of the values of the hits.
         * @return the filter.
         * @since 1.0.0
         */
        public fun <T> none(): SidebarSearchFilter<T> = SidebarSearchFilter { _, hits -> hits }
    }
}
