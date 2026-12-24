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

package com.davils.kiro.platform.audio.decode.internal

internal class PrefixTree {
    private var branches = IntArray(FIRST_SIZE)
    private var count = 2

    fun add(code: Long, size: Int, symbol: Int) {
        var node = 0
        for (depth in 1..<size) {
            val place = node + bitOf(code = code, depth = depth)
            if (branches[place] <= 0) {
                branches[place] = count
                count += 2
                if (count > branches.size) branches = branches.copyOf(branches.size * 2)
            }
            node = branches[place]
        }
        branches[node + bitOf(code = code, depth = size)] = symbol.inv()
    }

    private fun bitOf(code: Long, depth: Int): Int = (code shr CODE_BITS - depth and 1L).toInt()

    fun read(source: BitSource): Int {
        var node = branches[source.bit()]
        while (node > 0) node = branches[node + source.bit()]
        return node.inv()
    }

    companion object {
        const val CODE_BITS: Int = 32
        const val NOTHING: Int = -1
        private const val FIRST_SIZE: Int = 64
    }
}
