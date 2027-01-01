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

package com.davils.kiro.platform.terminal.screen.internal

import com.davils.kiro.platform.terminal.cell.internal.Row

private const val FIRST: Int = 64

internal class History(val limit: Int) {
    private var rows: Array<Row?> = arrayOfNulls(minOf(a = FIRST, b = limit))
    private var start: Int = 0

    var size: Int = 0
        private set

    var dropped: Long = 0
        private set

    operator fun get(index: Int): Row = checkNotNull(rows[(start + index) % rows.size]) { "No such line" }

    fun push(row: Row): Row? {
        if (size < limit) {
            if (size == rows.size) enlarge()
            rows[(start + size) % rows.size] = row
            size += 1
            return null
        }
        return row.takeIf { limit == 0 }?.also { dropped += 1 } ?: turn(row)
    }

    private fun turn(row: Row): Row? {
        val oldest = rows[start]
        rows[start] = row
        start = (start + 1) % rows.size
        dropped += 1
        return oldest
    }

    fun clear() {
        dropped += size
        reset()
    }

    fun replace(rows: List<Row>) {
        reset()
        rows.forEach { row -> val _ = push(row) }
    }

    private fun reset() {
        rows = arrayOfNulls(minOf(a = FIRST, b = limit))
        start = 0
        size = 0
    }

    private fun enlarge() {
        val larger = arrayOfNulls<Row>(minOf(a = rows.size * 2, b = limit))
        for (index in 0 until size) larger[index] = this[index]
        rows = larger
        start = 0
    }
}
