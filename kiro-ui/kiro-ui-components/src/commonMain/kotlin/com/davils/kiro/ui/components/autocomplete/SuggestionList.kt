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

internal class SuggestionList(private val suggestions: List<String>, private val filter: AutocompleteFilter) {
    fun matching(text: String): List<String> {
        val query = text.trim()
        val offered = suggestions.distinct()
        val found = offered.filter { suggestion -> filter.matches(query = query, suggestion = suggestion) }
        val isSettled = found.size == 1 && found.first() == text
        return found.takeUnless { isSettled }.orEmpty()
    }
}
