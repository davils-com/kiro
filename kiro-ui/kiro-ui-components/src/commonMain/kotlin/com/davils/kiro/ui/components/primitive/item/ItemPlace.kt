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

package com.davils.kiro.ui.components.primitive.item

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class ItemPlace {
    private var place: Int? by mutableStateOf(null)

    private var keys: List<ItemKey> = emptyList()

    var key: ItemKey? = null
        private set

    var index: Int?
        get() = place
        set(value) {
            key = value?.let(keys::getOrNull)
            place = value.takeIf { key != null }
        }

    fun take(index: Int, isTaken: Boolean) {
        if (isTaken) this.index = index
        if (!isTaken && this.index == index) this.index = null
    }

    fun bind(keys: List<ItemKey>, isKept: (Int) -> Boolean = { true }) {
        this.keys = keys
        val found = keys.indexOf(key)
        index = found.takeIf { place -> place >= 0 && isKept(place) }
    }
}
