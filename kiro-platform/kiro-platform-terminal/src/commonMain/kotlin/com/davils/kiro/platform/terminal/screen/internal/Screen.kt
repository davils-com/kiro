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
import com.davils.kiro.platform.terminal.picture.internal.StoredPicture

internal class Screen(columns: Int, rows: Int, historyLimit: Int) {
    val history: History = History(historyLimit)

    var columns: Int = columns
        private set

    var rows: Array<Row> = Array(rows) { Row(columns) }
        private set

    val height: Int get() = rows.size

    val top: Long get() = history.dropped + history.size

    operator fun get(y: Int): Row = rows[y]

    fun lineAt(number: Long): Row? {
        val index = number - history.dropped
        if (index in 0 until history.size) return history[index.toInt()]
        return rows.getOrNull((index - history.size).toInt())
    }

    fun pictures(): List<StoredPicture> {
        val all = (history.dropped until top + height).mapNotNull(::lineAt)
        val slices = all.flatMap(Row::slices).filter { slice -> slice.placement.isShown }
        return slices.map { slice -> slice.placement.stored }
    }

    fun scrollUp(region: Region, count: Int, back: Int, isKept: Boolean = true) {
        val steps = count.coerceIn(minimumValue = 0, maximumValue = region.height)
        if (region.width < columns) return shiftUp(region = region, count = steps, back = back)
        repeat(steps) { scrollOne(region = region, back = back, isKept = isKept) }
    }

    fun scrollDown(region: Region, count: Int, back: Int) {
        val steps = count.coerceIn(minimumValue = 0, maximumValue = region.height)
        if (region.width < columns) return shiftDown(region = region, count = steps, back = back)
        repeat(steps) {
            val last = rows[region.bottom - 1]
            rows.copyInto(
                destination = rows,
                destinationOffset = region.top + 1,
                startIndex = region.top,
                endIndex = region.bottom - 1,
            )
            last.clear(back)
            rows[region.top] = last
        }
    }

    fun erase(region: Region, back: Int) {
        for (y in region.top until region.bottom) {
            val row = rows[y]
            row.split(region.left)
            row.split(region.right)
            row.erase(from = region.left, to = region.right, back = back)
        }
    }

    fun clear(back: Int) {
        rows.forEach { row -> row.clear(back) }
    }

    fun cut(columns: Int, height: Int) {
        rows = Array(height) { y -> rows.getOrNull(y)?.resized(columns) ?: Row(columns) }
        this.columns = columns
    }

    fun take(columns: Int, history: List<Row>, rows: List<Row>, height: Int) {
        this.history.replace(history)
        this.rows = Array(height) { y -> rows.getOrNull(y) ?: Row(columns) }
        this.columns = columns
    }

    private fun scrollOne(region: Region, back: Int, isKept: Boolean) {
        val first = rows[region.top]
        rows.copyInto(
            destination = rows,
            destinationOffset = region.top,
            startIndex = region.top + 1,
            endIndex = region.bottom,
        )
        val next = free(first, isKept && region.top == 0 && history.limit > 0)
        next.clear(back)
        rows[region.bottom - 1] = next
    }

    private fun free(row: Row, isKept: Boolean): Row {
        if (!isKept) return row
        val oldest = history.push(row)
        return oldest?.takeIf { found -> found.columns == columns } ?: Row(columns)
    }

    private fun shiftUp(region: Region, count: Int, back: Int) {
        for (y in region.top until region.bottom - count) move(region = region, from = y + count, to = y)
        erase(region.withTop(region.bottom - count), back)
    }

    private fun shiftDown(region: Region, count: Int, back: Int) {
        for (y in region.bottom - 1 downTo region.top + count) move(region = region, from = y - count, to = y)
        erase(region.withBottom(region.top + count), back)
    }

    private fun move(region: Region, from: Int, to: Int) {
        listOf(rows[from], rows[to]).forEach { row ->
            row.split(region.left)
            row.split(region.right)
        }
        rows[to].take(source = rows[from], from = region.left, to = region.left, count = region.width)
    }

    private fun Region.withTop(top: Int): Region = Region(top = top, bottom = bottom, left = left, right = right)

    private fun Region.withBottom(bottom: Int): Region = Region(top = top, bottom = bottom, left = left, right = right)
}
