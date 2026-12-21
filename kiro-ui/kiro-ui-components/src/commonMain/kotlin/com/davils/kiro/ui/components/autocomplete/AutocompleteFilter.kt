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

package com.davils.kiro.ui.components.autocomplete

/**
 * Decides which suggestions of an [Autocomplete] match what is typed.
 *
 * @since 1.0.0
 */
public fun interface AutocompleteFilter {
    /**
     * Returns whether a suggestion is offered for a typed text.
     *
     * @param query the typed text, without the spaces around it.
     * @param suggestion the suggestion.
     * @return whether the suggestion is offered.
     * @since 1.0.0
     */
    public fun matches(query: String, suggestion: String): Boolean

    /**
     * Holds the filters that come with Kiro.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Offers a suggestion that contains the typed text anywhere, whatever its case.
         *
         * @since 1.0.0
         */
        public val Contains: AutocompleteFilter = AutocompleteFilter { query, suggestion ->
            suggestion.contains(other = query, ignoreCase = true)
        }

        /**
         * Offers a suggestion that starts with the typed text, whatever its case.
         *
         * @since 1.0.0
         */
        public val StartsWith: AutocompleteFilter = AutocompleteFilter { query, suggestion ->
            suggestion.startsWith(prefix = query, ignoreCase = true)
        }
    }
}
