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

import androidx.compose.runtime.Immutable

/**
 * The texts of an [Autocomplete] and how it finds and offers its suggestions.
 *
 * @property placeholder the text shown while the field is empty, which names the field without a label, or `null` for
 * none.
 * @property emptyText the text shown in place of the suggestions when none matches, or `null` to show nothing then.
 * @property filter decides which suggestions match what is typed.
 * @property isFirstHighlighted whether the first match is highlighted as soon as the suggestions show, so that Enter
 * takes it.
 * @property isClearable whether a button at the end of the field empties it.
 * @since 1.0.0
 */
@Immutable
public class AutocompleteOptions(
    public val placeholder: String? = null,
    public val emptyText: String? = null,
    public val filter: AutocompleteFilter = AutocompleteFilter.Contains,
    public val isFirstHighlighted: Boolean = false,
    public val isClearable: Boolean = false,
) {
    /**
     * Returns a copy of this [AutocompleteOptions] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        placeholder: String? = this.placeholder,
        emptyText: String? = this.emptyText,
        filter: AutocompleteFilter = this.filter,
        isFirstHighlighted: Boolean = this.isFirstHighlighted,
        isClearable: Boolean = this.isClearable,
    ): AutocompleteOptions = AutocompleteOptions(
        placeholder = placeholder,
        emptyText = emptyText,
        filter = filter,
        isFirstHighlighted = isFirstHighlighted,
        isClearable = isClearable,
    )

    override fun equals(other: Any?): Boolean = other is AutocompleteOptions && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AutocompleteOptions(" +
        "placeholder=${placeholder.orEmpty()}, " +
        "emptyText=${emptyText.orEmpty()}, " +
        "filter=$filter, " +
        "isFirstHighlighted=$isFirstHighlighted, " +
        "isClearable=$isClearable)"

    private fun values(): List<Any?> = listOf(
        placeholder,
        emptyText,
        filter,
        isFirstHighlighted,
        isClearable,
    )
}
