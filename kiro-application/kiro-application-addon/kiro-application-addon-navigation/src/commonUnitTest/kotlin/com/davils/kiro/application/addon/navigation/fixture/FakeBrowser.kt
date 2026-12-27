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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.host.internal.BrowserApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

internal class FakeBrowser(url: String, marker: Int? = null) : BrowserApi {
    private val listeners: MutableStateFlow<List<(Int?) -> Unit>> = MutableStateFlow(emptyList())

    val visits: MutableStateFlow<List<Visit>> = MutableStateFlow(listOf(Visit(marker = marker, url = url)))
    val position: MutableStateFlow<Int> = MutableStateFlow(0)
    val titles: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())

    val focuses: MutableStateFlow<Int> = MutableStateFlow(0)

    val stuck: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val capacity: MutableStateFlow<Int> = MutableStateFlow(Int.MAX_VALUE)

    val listening: Int get() = listeners.value.size

    val visit: Visit get() = visits.value[position.value]

    override val location: String get() = visit.url

    override val marker: Int? get() = visit.marker

    override fun push(marker: Int, url: String): Boolean {
        if (!isAccepted()) return false
        val kept = visits.value.take(position.value + 1)
        visits.value = kept + Visit(marker = marker, url = url)
        position.value = kept.size
        return true
    }

    override fun replace(marker: Int, url: String): Boolean {
        if (!isAccepted()) return false
        visits.update { found -> found.toMutableList().also { list -> list[position.value] = Visit(marker, url) } }
        return true
    }

    override fun go(delta: Int): Boolean {
        if (!isAccepted()) return false
        if (!stuck.value) move(delta)
        return true
    }

    override fun retitle(text: String) {
        titles.update { found -> found + text }
    }

    override fun takeFocus() {
        focuses.update { count -> count + 1 }
    }

    override fun listen(onPop: (marker: Int?) -> Unit): () -> Unit {
        listeners.update { found -> found + onPop }
        return { listeners.update { found -> found - onPop } }
    }

    fun back() {
        move(-1)
    }

    fun forward() {
        move(1)
    }

    fun move(delta: Int) {
        position.update { found -> (found + delta).coerceIn(minimumValue = 0, maximumValue = visits.value.lastIndex) }
        pop()
    }

    fun arrive(url: String) {
        val kept = visits.value.take(position.value + 1)
        visits.value = kept + Visit(marker = null, url = url)
        position.value = kept.size
        pop()
    }

    private fun isAccepted(): Boolean = capacity.getAndUpdate { left -> (left - 1).coerceAtLeast(0) } > 0

    private fun pop() {
        val marker = visit.marker
        listeners.value.forEach { listener -> listener(marker) }
    }
}
