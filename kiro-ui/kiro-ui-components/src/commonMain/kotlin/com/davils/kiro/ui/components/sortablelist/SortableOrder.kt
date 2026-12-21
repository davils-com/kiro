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

package com.davils.kiro.ui.components.sortablelist

internal class SortableOrder(private val groups: List<Int>) {
    fun bounds(index: Int): IntRange {
        val group = groups[index]
        val before = (index downTo 0).takeWhile { place -> groups[place] == group }
        val after = (index..groups.lastIndex).takeWhile { place -> groups[place] == group }
        return before.last()..after.last()
    }

    fun position(index: Int): Int = index - bounds(index).first + 1

    fun count(index: Int): Int = bounds(index).count()

    fun stepped(index: Int, step: Int): Int? = (index + step).takeIf { target -> target in bounds(index) }

    fun isShared(first: Int, second: Int): Boolean = second in bounds(first)
}
