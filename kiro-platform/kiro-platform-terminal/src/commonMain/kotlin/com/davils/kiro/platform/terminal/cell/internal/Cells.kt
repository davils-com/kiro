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

package com.davils.kiro.platform.terminal.cell.internal

import com.davils.kiro.platform.terminal.cell.TerminalLink

internal class Cells(
    val text: IntArray,
    val front: IntArray,
    val back: IntArray,
    val style: IntArray,
    var underline: IntArray? = null,
    var clusters: Array<String?>? = null,
    var links: Array<TerminalLink?>? = null,
) {
    val size: Int get() = text.size

    constructor(size: Int) : this(
        text = IntArray(size),
        front = IntArray(size),
        back = IntArray(size),
        style = IntArray(size),
    )

    fun copy(size: Int = this.size): Cells = Cells(
        text = text.copyOf(size),
        front = front.copyOf(size),
        back = back.copyOf(size),
        style = style.copyOf(size),
        underline = underline?.copyOf(size),
        clusters = clusters?.copyOf(size),
        links = links?.copyOf(size),
    )

    fun put(column: Int, code: Int, pen: Pen, bits: Int) {
        text[column] = code
        front[column] = pen.front
        back[column] = pen.back
        style[column] = pen.style or bits
        extras(from = column, to = column + 1, pen = pen)
    }

    fun putAscii(bytes: ByteArray, from: Int, column: Int, count: Int, pen: Pen) {
        for (index in 0 until count) text[column + index] = bytes[from + index].toInt()
        val end = column + count
        front.fill(element = pen.front, fromIndex = column, toIndex = end)
        back.fill(element = pen.back, fromIndex = column, toIndex = end)
        style.fill(element = pen.style, fromIndex = column, toIndex = end)
        extras(from = column, to = end, pen = pen)
    }

    fun erase(from: Int, to: Int, back: Int) {
        text.fill(element = 0, fromIndex = from, toIndex = to)
        front.fill(element = 0, fromIndex = from, toIndex = to)
        this.back.fill(element = back, fromIndex = from, toIndex = to)
        style.fill(element = 0, fromIndex = from, toIndex = to)
        underline?.fill(element = 0, fromIndex = from, toIndex = to)
        clusters?.fill(element = null, fromIndex = from, toIndex = to)
        links?.fill(element = null, fromIndex = from, toIndex = to)
    }

    fun take(source: Cells, from: Int, to: Int, count: Int) {
        val end = from + count
        source.text.copyInto(destination = text, destinationOffset = to, startIndex = from, endIndex = end)
        source.front.copyInto(destination = front, destinationOffset = to, startIndex = from, endIndex = end)
        source.back.copyInto(destination = back, destinationOffset = to, startIndex = from, endIndex = end)
        source.style.copyInto(destination = style, destinationOffset = to, startIndex = from, endIndex = end)
        takeExtras(source = source, from = from, to = to, count = count)
    }

    fun cluster(column: Int, text: String) {
        val known = clusters ?: arrayOfNulls<String>(size).also { created -> clusters = created }
        known[column] = text
    }

    private fun takeExtras(source: Cells, from: Int, to: Int, count: Int) {
        val end = from + count
        if (source.underline != null && underline == null) underline = IntArray(size)
        if (source.clusters != null && clusters == null) clusters = arrayOfNulls(size)
        if (source.links != null && links == null) links = arrayOfNulls(size)
        underline?.let { own ->
            source.underline?.copyInto(destination = own, destinationOffset = to, startIndex = from, endIndex = end)
                ?: own.fill(element = 0, fromIndex = to, toIndex = to + count)
        }
        clusters?.let { own ->
            source.clusters?.copyInto(destination = own, destinationOffset = to, startIndex = from, endIndex = end)
                ?: own.fill(element = null, fromIndex = to, toIndex = to + count)
        }
        links?.let { own ->
            source.links?.copyInto(destination = own, destinationOffset = to, startIndex = from, endIndex = end)
                ?: own.fill(element = null, fromIndex = to, toIndex = to + count)
        }
    }

    private fun extras(from: Int, to: Int, pen: Pen) {
        if (pen.underline != 0 && underline == null) underline = IntArray(size)
        if (pen.link != null && links == null) links = arrayOfNulls(size)
        underline?.fill(element = pen.underline, fromIndex = from, toIndex = to)
        clusters?.fill(element = null, fromIndex = from, toIndex = to)
        links?.fill(element = pen.link, fromIndex = from, toIndex = to)
    }
}
