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

package com.davils.kiro.platform.audio.decode.internal.vorbis

import com.davils.kiro.platform.audio.decode.internal.PrefixTree

internal class Codebook(bits: PackedBits, allowance: Allowance = Allowance()) {
    val dimensions: Int
    private val entries: Int
    private val tree = PrefixTree()
    private var values = IntArray(0)
    private var lowest = 0f
    private var step = 0f
    private var isSequence = false
    private var isProduct = false

    val hasVectors: Boolean get() = values.isNotEmpty()

    init {
        ensure(bits.bits(MARK_BITS) == MARK)
        dimensions = bits.bits(DIMENSION_BITS)
        entries = bits.bits(ENTRY_BITS)
        ensure(entries > 0 && !bits.isOver)
        allowance.take(entries.toLong())
        build(sizesOf(bits))
        vectors(bits = bits, allowance = allowance)
        bits.check()
    }

    fun read(bits: PackedBits): Int = tree.read(bits).takeUnless { bits.isOver } ?: PrefixTree.NOTHING

    fun add(entry: Int, into: FloatArray, start: Int, stride: Int, count: Int = dimensions) {
        var divisor = 1
        var last = 0f
        for (index in 0..<count) {
            val place = (entry / divisor % values.size).takeIf { isProduct } ?: (entry * dimensions + index)
            val value = values[place] * step + lowest + last
            if (isSequence) last = value
            into[start + index * stride] += value
            divisor *= values.size.takeIf { isProduct && index < dimensions - 1 } ?: 1
        }
    }

    private fun sizesOf(bits: PackedBits): IntArray {
        val sizes = IntArray(entries)
        val isOrdered = bits.isSet()
        if (isOrdered) {
            ordered(bits = bits, sizes = sizes)
            return sizes
        }
        val isSparse = bits.isSet()
        for (entry in sizes.indices) {
            val isUsed = !isSparse || bits.isSet()
            if (isUsed) sizes[entry] = bits.bits(SIZE_BITS) + 1
        }
        return sizes
    }

    private fun ordered(bits: PackedBits, sizes: IntArray) {
        var size = bits.bits(SIZE_BITS) + 1
        var entry = 0
        while (entry < entries) {
            val count = bits.bits(bitsFor(entries - entry))
            ensure(count <= entries - entry && size <= PrefixTree.CODE_BITS && !bits.isOver)
            sizes.fill(element = size, fromIndex = entry, toIndex = entry + count)
            entry += count
            size++
        }
    }

    private fun build(sizes: IntArray) {
        val free = LongArray(PrefixTree.CODE_BITS + 1) { TAKEN }
        free[0] = 0L
        sizes.forEachIndexed { entry, size ->
            if (size > 0) {
                val depth = (size downTo 0).firstOrNull { place -> free[place] != TAKEN }
                ensure(depth != null)
                val code = free[depth ?: 0]
                free[depth ?: 0] = TAKEN
                for (place in (depth ?: 0) + 1..size) free[place] = code + (1L shl PrefixTree.CODE_BITS - place)
                tree.add(code = code, size = size, symbol = entry)
            }
        }
        val single = sizes.indexOf(1).takeIf { sizes.count { size -> size > 0 } == 1 }
        if (single != null && single >= 0) {
            tree.add(code = free[1], size = 1, symbol = single)
            free[1] = TAKEN
        }
        ensure(free[0] != TAKEN || free.all { code -> code == TAKEN })
    }

    private fun vectors(bits: PackedBits, allowance: Allowance) {
        val kind = bits.bits(KIND_BITS)
        ensure(kind <= 2)
        if (kind == 0) return
        lowest = packedFloat(bits.bits(FLOAT_BITS))
        step = packedFloat(bits.bits(FLOAT_BITS))
        ensure(lowest.isFinite() && step.isFinite())
        val valueBits = bits.bits(KIND_BITS) + 1
        isSequence = bits.isSet()
        isProduct = kind == 1
        ensure(dimensions > 0)
        val root = rootOf(entries).toLong()
        val count = root.takeIf { isProduct } ?: (entries.toLong() * dimensions)
        allowance.take(count)
        values = IntArray(count.toInt()) { bits.bits(valueBits) }
    }

    private fun rootOf(count: Int): Int {
        var root = 1
        while (isWithin(root = root + 1, count = count)) root++
        return root
    }

    private fun isWithin(root: Int, count: Int): Boolean {
        var product = 1L
        var index = 0
        while (index < dimensions && product <= count) {
            product *= root
            index++
        }
        return product <= count
    }

    private companion object {
        const val MARK: Int = 0x564342
        const val MARK_BITS: Int = 24
        const val DIMENSION_BITS: Int = 16
        const val ENTRY_BITS: Int = 24
        const val SIZE_BITS: Int = 5
        const val KIND_BITS: Int = 4
        const val FLOAT_BITS: Int = 32
        const val TAKEN: Long = -1L
    }
}
