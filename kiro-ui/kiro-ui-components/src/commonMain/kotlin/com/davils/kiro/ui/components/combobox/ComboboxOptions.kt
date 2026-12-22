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

package com.davils.kiro.ui.components.combobox

import androidx.compose.runtime.Immutable

/**
 * The texts of a [Combobox] and whether its value is wrong.
 *
 * @property placeholder the text of the trigger while no item is picked, or `null` for the text of the translations.
 * @property emptyText the text of the menu when no item matches the query, or `null` for the text of the translations.
 * @property isInvalid whether the trigger shows the invalid state, which it also takes from a field around it.
 * @since 1.0.0
 */
@Immutable
public class ComboboxOptions(
    public val placeholder: String? = null,
    public val emptyText: String? = null,
    public val isInvalid: Boolean = false,
) {
    /**
     * Returns a copy of this [ComboboxOptions] with the given values replaced and every other value kept.
     *
     * @param placeholder the new value of [placeholder].
     * @param emptyText the new value of [emptyText].
     * @param isInvalid the new value of [isInvalid].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        placeholder: String? = this.placeholder,
        emptyText: String? = this.emptyText,
        isInvalid: Boolean = this.isInvalid,
    ): ComboboxOptions = ComboboxOptions(placeholder = placeholder, emptyText = emptyText, isInvalid = isInvalid)

    override fun equals(other: Any?): Boolean = other is ComboboxOptions && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ComboboxOptions(" +
        "placeholder=${placeholder.orEmpty()}, " +
        "emptyText=${emptyText.orEmpty()}, " +
        "isInvalid=$isInvalid)"

    private fun values(): List<Any?> = listOf(
        placeholder,
        emptyText,
        isInvalid,
    )
}
