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

package com.davils.kiro.ui.components.radiogroup

import androidx.compose.runtime.Stable
import com.davils.kiro.ui.components.primitive.roving.rovingStop

@Stable
internal class RadioRegistry {
    private var asked: RadioItem? = null

    var group: RadioGroupNode? = null

    val items: List<RadioItem> get() = group?.items.orEmpty()

    val focused: Int get() = items.indexOfFirst { item -> item.isFocused }

    val flags: List<Boolean>
        get() {
            val flags = items.map { item -> item.isEnabled }
            return flags.takeIf { focused >= 0 }.orEmpty()
        }

    fun isStop(item: RadioItem, selected: Any?): Boolean {
        val held = items
        val preferred = held.indexOfFirst { shown -> shown.value == selected }
        val stop = rovingStop(preferred = preferred, isEnabled = held.map { shown -> shown.isEnabled })
        return item.isFocused || item === asked || held.getOrNull(stop) === item
    }

    fun choose(index: Int) {
        choose(items[index])
    }

    fun choose(item: RadioItem) {
        asked = item
        item.requester.requestFocus()
        item.onSelect()
        asked = null
    }
}
