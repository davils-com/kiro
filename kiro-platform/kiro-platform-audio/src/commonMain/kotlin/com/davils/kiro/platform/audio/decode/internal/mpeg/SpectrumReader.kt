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

package com.davils.kiro.platform.audio.decode.internal.mpeg

import com.davils.kiro.platform.audio.decode.internal.BitReader

internal class SpectrumReader(
    private val reader: BitReader,
    private val granule: Granule,
    private val lines: IntArray,
) {
    fun read(end: Int): Boolean {
        lines.fill(0)
        val last = granule.pairs * 2
        var line = 0
        granule.tables.forEachIndexed { region, table ->
            line = region(table = table, start = line, end = minOf(a = granule.regionEnds[region], b = last))
        }
        if (reader.position > end) return false
        quads(start = line, end = end)
        return true
    }

    private fun region(table: Int, start: Int, end: Int): Int {
        val tree = HuffmanTree.of(table)
        val extra = HuffmanTree.extraBitsOf(table)
        for (line in start..<end step 2) {
            val symbol = tree?.read(reader) ?: 0
            lines[line] = signed(size = symbol shr SYMBOL_BITS, extra = extra)
            lines[line + 1] = signed(size = symbol and LARGEST, extra = extra)
        }
        return maxOf(a = start, b = end)
    }

    private fun signed(size: Int, extra: Int): Int {
        if (size == 0) return 0
        val full = size + reader.bits(extra.takeIf { size == LARGEST } ?: 0)
        return full * (1 - 2 * reader.bit())
    }

    private fun quad(): Int {
        if (granule.hasFlatQuads) return reader.bits(QUAD) xor LARGEST
        return HuffmanTree.quads.read(reader)
    }

    private fun quads(start: Int, end: Int) {
        var line = start
        while (reader.position < end && line + QUAD <= lines.size) {
            val symbol = quad()
            for (index in 0..<QUAD) {
                val place = QUAD - 1 - index
                val isSet = symbol shr place and 1 == 1
                if (isSet) lines[line + index] = 1 - 2 * reader.bit()
            }
            if (reader.position > end) lines.fill(element = 0, fromIndex = line, toIndex = line + QUAD)
            line += QUAD
        }
    }

    private companion object {
        const val SYMBOL_BITS: Int = 4
        const val LARGEST: Int = 15
        const val QUAD: Int = 4
    }
}
