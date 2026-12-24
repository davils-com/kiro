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

import com.davils.kiro.platform.audio.decode.internal.PrefixTree

internal object HuffmanTree {
    private const val LEAF: Int = 3
    private const val RADIX: Int = 36
    private const val SYMBOL_BITS: Int = 4
    private const val FIRST_ESCAPED: Int = 16
    private const val SECOND_ESCAPED: Int = 24
    private const val QUADS: Int = 32

    private val trees: Map<Int, PrefixTree> = HuffmanCodes.leaves.mapValues { leaf -> treeOf(leaf.value) }
    private val extraBits: List<Int> = listOf(1, 2, 3, 4, 6, 8, 10, 13, 4, 5, 6, 7, 8, 9, 11, 13)

    private val escaped: List<Int> = listOf(SECOND_ESCAPED, FIRST_ESCAPED)

    val quads: PrefixTree = trees.getValue(QUADS)

    fun of(table: Int): PrefixTree? = trees[escaped.firstOrNull { first -> table >= first } ?: table]

    fun extraBitsOf(table: Int): Int = extraBits.getOrNull(table - FIRST_ESCAPED) ?: 0

    private fun treeOf(leaves: String): PrefixTree {
        val tree = PrefixTree()
        var code = 0L
        for (index in leaves.indices step LEAF) {
            val [high, low, size] = leaves.substring(startIndex = index, endIndex = index + LEAF).map(::digitOf)
            tree.add(code = code, size = size, symbol = high shl SYMBOL_BITS or low)
            code += 1L shl PrefixTree.CODE_BITS - size
        }
        return tree
    }

    private fun digitOf(char: Char): Int = char.digitToInt(RADIX)
}
