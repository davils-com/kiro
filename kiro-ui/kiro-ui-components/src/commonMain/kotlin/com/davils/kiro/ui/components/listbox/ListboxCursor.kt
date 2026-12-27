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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.ItemPlace

private const val NOWHERE: Int = -1

@Stable
internal class ListboxCursor {
    private val held = ItemPlace()
    private val asked = ItemPlace()
    private val start = ItemPlace()
    private var keys: List<ItemKey> = emptyList()

    val focused: Int get() = held.index ?: NOWHERE

    var requested: Int? by asked::index

    var anchor: Int? by start::index

    var typed: String by mutableStateOf("")

    var isInside: Boolean = false

    fun bind(keys: List<ItemKey>, flags: List<Boolean>) {
        val place = held.index
        val isChanged = this.keys != keys
        this.keys = keys
        listOf(held, asked, start).forEach { bound -> bound.bind(keys) }
        if (!isChanged || !isInside || place == null) return
        (held.index ?: nearest(place = place, flags = flags))?.let(::focus)
    }

    fun reach(index: Int) {
        held.index = index
    }

    fun focus(index: Int) {
        held.index = index
        asked.index = index
    }

    private fun nearest(place: Int, flags: List<Boolean>): Int? {
        val after = (place..flags.lastIndex).firstOrNull(flags::get)
        return after ?: flags.lastIndexOf(element = true).takeIf { index -> index >= 0 }
    }
}
