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

package com.davils.kiro.platform.foreign.linux

import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

internal class PulledBytes(probe: MemorySegment) {
    private val fields = probe.reinterpret(PROBE_BYTES)

    var buffer: MemorySegment
        get() = fields.get(ValueLayout.ADDRESS, BUFFER_PLACE)
        set(value) {
            fields.set(ValueLayout.ADDRESS, BUFFER_PLACE, value)
        }

    val offset: Long get() = fields.get(ValueLayout.JAVA_LONG, OFFSET_PLACE)

    val size: Long get() = Integer.toUnsignedLong(fields.get(ValueLayout.JAVA_INT, SIZE_PLACE))

    val isCurrent: Boolean
        get() {
            val mark = buffer.reinterpret(MARK_PLACE + Long.SIZE_BYTES).get(ValueLayout.JAVA_LONG, MARK_PLACE)
            return mark == offset || mark == UNMARKED
        }

    companion object {
        const val MARK_PLACE: Long = 96L

        private const val PROBE_BYTES: Long = 40L

        private const val BUFFER_PLACE: Long = 16L

        private const val OFFSET_PLACE: Long = 24L

        private const val SIZE_PLACE: Long = 32L

        private const val UNMARKED: Long = -1L

        fun mark(buffer: MemorySegment, at: Long) {
            buffer.reinterpret(MARK_PLACE + Long.SIZE_BYTES).set(ValueLayout.JAVA_LONG, MARK_PLACE, at)
        }
    }
}
