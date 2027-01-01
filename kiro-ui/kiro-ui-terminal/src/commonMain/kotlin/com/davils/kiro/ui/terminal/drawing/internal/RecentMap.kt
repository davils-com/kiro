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

package com.davils.kiro.ui.terminal.drawing.internal

internal class RecentMap<K : Any, V : Any>(private val most: Int) {
    private val halves: List<MutableMap<K, V>> = listOf(HashMap(), HashMap())
    private var current: Int = 0

    fun getOrPut(key: K, make: (K) -> V): V =
        halves[current][key] ?: keep(key = key, value = halves[1 - current][key] ?: make(key))

    private fun keep(key: K, value: V): V {
        if (halves[current].size >= most) {
            current = 1 - current
            halves[current].clear()
        }
        halves[current][key] = value
        return value
    }
}
