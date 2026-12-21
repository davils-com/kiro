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

internal class ListboxTypeahead(private val labels: List<String>, private val flags: List<Boolean>) {
    fun target(typed: String, current: Int): Int? {
        val first = typed.firstOrNull() ?: return null
        val isRepeated = typed.all { char -> char.equals(other = first, ignoreCase = true) }
        val query = typed.take(1).takeIf { isRepeated } ?: typed
        val start = (current + 1).takeIf { isRepeated } ?: current.coerceAtLeast(minimumValue = 0)
        val order = List(labels.size) { step -> (start + step) % labels.size }
        return order.firstOrNull { index -> flags[index] && labels[index].startsWith(query, ignoreCase = true) }
    }
}
