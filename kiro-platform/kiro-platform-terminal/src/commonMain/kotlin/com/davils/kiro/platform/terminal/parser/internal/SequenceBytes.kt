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

package com.davils.kiro.platform.terminal.parser.internal

private const val FIRST: Int = 256

private const val KEPT: Int = 65_536

internal class SequenceBytes(private val limit: Int) {
    private var bytes: ByteArray = ByteArray(FIRST)

    var size: Int = 0
        private set

    var isTooLong: Boolean = false
        private set

    fun clear() {
        size = 0
        isTooLong = false
        if (bytes.size > KEPT) bytes = ByteArray(FIRST)
    }

    fun add(source: ByteArray, from: Int, to: Int) {
        val count = to - from
        if (isTooLong || size + count > limit) {
            isTooLong = true
            return
        }
        if (size + count > bytes.size) bytes = bytes.copyOf(maxOf(a = bytes.size * 2, b = size + count))
        source.copyInto(destination = bytes, destinationOffset = size, startIndex = from, endIndex = to)
        size += count
    }

    fun byteAt(index: Int): Int = bytes[index].toInt()

    fun indexOf(byte: Char, from: Int = 0): Int {
        for (index in from until size) if (bytes[index].toInt() == byte.code) return index
        return -1
    }

    fun text(from: Int = 0, to: Int = size): String = bytes.decodeToString(startIndex = from, endIndex = to)
}
