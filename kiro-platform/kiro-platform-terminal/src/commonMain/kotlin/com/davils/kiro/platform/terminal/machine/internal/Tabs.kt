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

package com.davils.kiro.platform.terminal.machine.internal

private const val DISTANCE: Int = 8

internal class Tabs(columns: Int) {
    private var stops: BooleanArray = BooleanArray(columns) { column -> column % DISTANCE == 0 }

    operator fun set(column: Int, isStop: Boolean) {
        stops[column] = isStop
    }

    fun next(column: Int, last: Int): Int {
        for (next in column + 1..last) if (stops[next]) return next
        return last
    }

    fun previous(column: Int): Int {
        for (next in column - 1 downTo 0) if (stops[next]) return next
        return 0
    }

    fun clear() {
        stops.fill(false)
    }

    fun reset() {
        stops = BooleanArray(stops.size) { column -> column % DISTANCE == 0 }
    }

    fun resize(columns: Int) {
        val old = stops
        stops = BooleanArray(columns) { column -> old.getOrNull(column) ?: (column % DISTANCE == 0) }
    }
}
