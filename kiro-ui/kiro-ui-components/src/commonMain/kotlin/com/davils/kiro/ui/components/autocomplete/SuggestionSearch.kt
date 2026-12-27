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

import com.davils.kiro.ui.components.menu.HighlightKeeper
import com.davils.kiro.ui.components.menu.MenuController

internal class SuggestionSearch(controller: MenuController, var text: String) {
    private val keeper = HighlightKeeper(controller)

    fun offer(
        suggestions: SuggestionList,
        options: AutocompleteOptions,
        isOpen: Boolean,
        onPick: (String) -> Unit,
    ): Offer {
        val entries = suggestions.matching(text).map { match -> entryOf(match) { onPick(match) } }
        val isShown = isOpen && (entries.isNotEmpty() || options.emptyText != null)
        keeper.follow(
            entries = entries,
            subject = Pair(first = text, second = isShown),
            start = 0.takeIf { options.isFirstHighlighted && isShown && entries.isNotEmpty() },
        )
        return Offer(entries = entries, isShown = isShown)
    }
}
