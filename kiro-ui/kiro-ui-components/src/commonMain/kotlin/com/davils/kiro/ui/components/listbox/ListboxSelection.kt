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

import com.davils.kiro.ui.components.primitive.selection.toggledIn

internal class ListboxSelection<T>(
    private val values: List<T>,
    private val flags: List<Boolean>,
    val isMultiple: Boolean,
) {
    fun chosen(selected: Set<T>, index: Int): Set<T> {
        if (isMultiple) return toggledIn(selected = selected, value = values[index], isMultiple = true)
        return setOf(values[index])
    }

    fun range(anchor: Int, target: Int, selected: Set<T> = emptySet()): Set<T> {
        val span = minOf(a = anchor, b = target)..maxOf(a = anchor, b = target)
        val taken = values.filterIndexed { index, value ->
            (flags[index] && index in span) || (!flags[index] && value in selected)
        }
        return taken.toSet()
    }

    fun all(selected: Set<T> = emptySet()): Set<T> = range(anchor = 0, target = values.lastIndex, selected = selected)
}
