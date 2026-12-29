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

package com.davils.kiro.ui.components.sidebar.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Joins a [SidebarSearchField] with its [SidebarSearchHits]: it holds which hit is highlighted, which the keys of the
 * field move and take, and brings the focus into the field.
 *
 * @param T the type of the values of the hits.
 * @since 1.0.0
 */
@Stable
public class SidebarSearchState<T> {
    private var shown: List<SidebarSearchHit<T>> by mutableStateOf(emptyList())

    private var marked: T? by mutableStateOf(null)

    private var query: String = ""

    private var onSelect: (T) -> Unit = {}

    private var served: Int = 0

    internal var isMoved: Boolean by mutableStateOf(false)
        private set

    internal var requests: Int by mutableIntStateOf(0)
        private set

    internal val isWanted: Boolean get() = requests != served

    /**
     * The value of the highlighted hit, which Enter takes: the first one until the arrow keys or the pointer choose
     * another, or `null` while no hit is shown.
     *
     * @since 1.0.0
     */
    public val highlighted: T?
        get() {
            val values = shown.map { hit -> hit.value }
            return marked.takeIf { value -> value in values } ?: values.firstOrNull()
        }

    /**
     * Brings the focus into the field, such as for a shortcut. A sidebar that is collapsed to its icons is opened
     * first.
     *
     * @since 1.0.0
     */
    public fun focus() {
        requests += 1
    }

    internal fun serve() {
        served = requests
    }

    internal fun offer(query: String, hits: List<SidebarSearchHit<T>>, onSelect: (T) -> Unit) {
        if (query != this.query) {
            marked = null
            isMoved = false
        }
        this.query = query
        this.onSelect = onSelect
        if (hits != shown) shown = hits
    }

    internal fun withdraw() {
        shown = emptyList()
    }

    internal fun point(value: T) {
        marked = value
        isMoved = false
    }

    internal fun move(step: Int): Boolean {
        val values = shown.map { hit -> hit.value }
        if (values.isEmpty()) return false
        val next = values.indexOf(highlighted) + step
        marked = values[next.mod(values.size)]
        isMoved = true
        return true
    }

    internal fun take(): Boolean {
        val hit = shown.find { hit -> hit.value == highlighted } ?: return false
        onSelect(hit.value)
        return true
    }
}

/**
 * Creates a [SidebarSearchState] and remembers it across recompositions.
 *
 * @param T the type of the values of the hits.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun <T> rememberSidebarSearchState(): SidebarSearchState<T> = remember { SidebarSearchState() }
