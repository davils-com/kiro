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

package com.davils.kiro.platform.terminal.block.internal

import com.davils.kiro.platform.terminal.cell.internal.Pen
import com.davils.kiro.platform.terminal.cell.internal.Row

internal class TextBlock(val text: String, val size: TextSize, val width: Int, pen: Pen) {
    private val rows: MutableList<Row> = mutableListOf()

    val front: Int = pen.front
    val back: Int = pen.back
    val style: Int = pen.style

    fun hang(row: Row, slice: TextSlice) {
        rows += row
        row.blocks += slice
    }

    fun end() {
        rows.forEach { row -> row.drop(this) }
        rows.clear()
    }
}
