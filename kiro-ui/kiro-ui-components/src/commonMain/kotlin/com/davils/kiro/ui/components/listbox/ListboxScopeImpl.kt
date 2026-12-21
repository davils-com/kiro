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

import androidx.compose.runtime.Composable
import com.davils.kiro.ui.icons.IconGraphic

internal class ListboxScopeImpl<T> : ListboxScope<T> {
    private val closed = mutableListOf<ListboxSection<T>>()
    private val open = mutableListOf<ListboxOption<T>>()
    private var label: String? = null
    private var count = 0

    var indicator: (@Composable () -> Unit)? = null
        private set

    var empty: (@Composable () -> Unit)? = null
        private set

    val sections: List<ListboxSection<T>>
        get() {
            close(next = label)
            return closed.toList()
        }

    override fun option(
        value: T,
        label: String,
        enabled: Boolean,
        description: String?,
        icon: IconGraphic?,
        shortcut: String?,
    ) {
        open += ListboxOption(
            value = value,
            label = label,
            isEnabled = enabled,
            description = description,
            icon = icon,
            shortcut = shortcut,
        )
    }

    override fun group(label: String, content: ListboxScope<T>.() -> Unit) {
        val outer = this.label
        close(next = label)
        content()
        close(next = outer)
    }

    override fun indicator(content: @Composable () -> Unit) {
        indicator = content
    }

    override fun empty(content: @Composable () -> Unit) {
        empty = content
    }

    private fun close(next: String?) {
        if (open.isNotEmpty()) {
            closed += ListboxSection(label = label, options = open.toList(), start = count)
            count += open.size
            open.clear()
        }
        label = next
    }
}
