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

/**
 * Returns this list with the element at one place moved to another, as a [SortableList] reports a move.
 *
 * @param T the type of the elements.
 * @param from the place of the element before the move.
 * @param to the place of the element after the move.
 * @return a new list with the element moved; this list when a place lies outside of it.
 * @since 1.0.0
 */
public fun <T> List<T>.moved(from: Int, to: Int): List<T> {
    if (from !in indices || to !in indices) return this
    val rest = toMutableList()
    rest.add(index = to, element = rest.removeAt(from))
    return rest.toList()
}
