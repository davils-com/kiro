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

package com.davils.kiro.ui.components.listbox

internal class ListboxModel<T>(
    val sections: List<ListboxSection<T>>,
    val columns: Int,
    val isMultiple: Boolean,
    isEnabled: Boolean,
) {
    val options: List<ListboxOption<T>> = sections.flatMap { section -> section.options }

    val flags: List<Boolean> = options.map { option -> option.isEnabled && isEnabled }

    val grid: ListboxGrid = ListboxGrid(
        sections = sections.map { section -> section.options.size },
        columns = columns,
        flags = flags,
    )

    val selection: ListboxSelection<T> = ListboxSelection(
        values = options.map { option -> option.value },
        flags = flags,
        isMultiple = isMultiple,
    )

    val typeahead: ListboxTypeahead = ListboxTypeahead(
        labels = options.map { option -> option.label },
        flags = flags,
    )

    fun tabbable(focused: Int, selected: Set<T>): Int? {
        val chosen = options.indices.firstOrNull { index -> flags[index] && options[index].value in selected }
        return focused.takeIf { index -> flags.getOrNull(index) == true } ?: chosen ?: grid.first()
    }

    fun stateOf(index: Int, selected: Set<T>, tabbable: Int?): ListboxOptionState = ListboxOptionState(
        isSelected = options[index].value in selected,
        isTabbable = index == tabbable,
        isEnabled = flags[index],
        isMultiple = isMultiple,
    )
}
