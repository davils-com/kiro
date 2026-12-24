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

package com.davils.kiro.platform.foreign

import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

internal class NativeBlock(val start: Long, private val bytes: ByteArray) {
    fun copy(from: Long, into: MemorySegment, offset: Long, length: Long): Int {
        val place = (from - start).toInt()
        val count = minOf(a = (bytes.size - place).toLong(), b = length).toInt()
        if (count <= 0) return 0
        MemorySegment.copy(bytes, place, into, ValueLayout.JAVA_BYTE, offset, count)
        return count
    }

    companion object {
        const val SIZE: Int = 1 shl 16

        fun startOf(position: Long): Long = position - position % SIZE
    }
}
