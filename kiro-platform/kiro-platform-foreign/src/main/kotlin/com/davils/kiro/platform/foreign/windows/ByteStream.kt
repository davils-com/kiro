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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemoryLayout
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap

@DavilsPlatformBinding
internal class ByteStream private constructor(private val bytes: NativeBytes) {
    private val address = Arena.ofAuto().allocate(ValueLayout.ADDRESS)
    private var position = 0L
    private var owners = 1

    @Synchronized
    private fun hold(): Int = ++owners

    @Synchronized
    private fun release(address: Long): Int {
        owners--
        if (owners == 0) streams.remove(address)
        return owners
    }

    @Synchronized
    private fun read(into: MemorySegment, length: Int, done: MemorySegment): Int {
        val size = Integer.toUnsignedLong(length)
        val count = bytes.read(at = position, into = into.reinterpret(size))
        position += count.coerceAtLeast(0)
        val isAsked = done.address() != 0L
        if (isAsked) done.reinterpret(WORD).set(ValueLayout.JAVA_INT, 0L, count.coerceAtLeast(0))
        return FAILED.takeIf { count < 0 } ?: SHORT.takeIf { count < size } ?: 0
    }

    @Synchronized
    private fun seek(by: Long, origin: Int, found: MemorySegment): Int {
        val start = listOf(0L, position, bytes.size).getOrNull(origin)
        val target = start?.plus(by) ?: -1L
        if (target < 0L) return WRONG
        position = target
        val isAsked = found.address() != 0L
        if (isAsked) found.reinterpret(Long.SIZE_BYTES.toLong()).set(ValueLayout.JAVA_LONG, 0L, target)
        return 0
    }

    private fun describe(into: MemorySegment): Int {
        val description = into.reinterpret(DESCRIPTION).fill(0)
        description.set(ValueLayout.JAVA_INT, KIND, STREAM)
        description.set(ValueLayout.JAVA_LONG, SIZE, bytes.size)
        return 0
    }

    companion object {
        private const val WORD: Long = 4L
        private const val DESCRIPTION: Long = 80L
        private const val KIND: Long = 8L
        private const val SIZE: Long = 16L
        private const val STREAM: Int = 2
        private const val SHORT: Int = 1
        private const val ID_SIZE: Long = 16L
        private const val RELEASED: Int = 0
        private const val LAST: Int = 3
        private const val FAILED: Int = 0x8000_4005.toInt()
        private const val WRONG: Int = 0x8003_0001.toInt()
        private const val MISSING: Int = 0x8000_4001.toInt()
        private const val NO_INTERFACE: Int = 0x8000_4002.toInt()

        private val streams: MutableMap<Long, ByteStream> = ConcurrentHashMap()
        private val pointer: MemoryLayout = ValueLayout.ADDRESS
        private val integer: MemoryLayout = ValueLayout.JAVA_INT
        private val wide: MemoryLayout = ValueLayout.JAVA_LONG

        private val shapes: List<ByteArray> by lazy {
            val names = listOf(
                "00000000-0000-0000-C000-000000000046",
                "0C733A30-2A1C-11CE-ADE5-00AA0044773D",
                "0000000C-0000-0000-C000-000000000046",
            )
            Arena.ofConfined().use { arena ->
                names.map { name -> ComObject.idOf(arena, name).toArray(ValueLayout.JAVA_BYTE) }
            }
        }

        private val table: MemorySegment by lazy {
            val functions = listOf(
                method(pointer, pointer) { stream, values -> stream.query(values) },
                method { stream, _ -> stream.hold() },
                method { stream, values -> stream.release(segmentOf(values[0]).address()) },
                method(pointer, integer, pointer) { stream, values ->
                    stream.read(
                        into = segmentOf(values[1]),
                        length = values[2] as? Int ?: 0,
                        done = segmentOf(values[LAST]),
                    )
                },
                method(pointer, integer, pointer),
                method(wide, integer, pointer) { stream, values ->
                    stream.seek(
                        by = values[1] as? Long ?: 0L,
                        origin = values[2] as? Int ?: 0,
                        found = segmentOf(values[LAST]),
                    )
                },
                method(wide),
                method(pointer, wide, pointer, pointer),
                method(integer) { _, _ -> 0 },
                method { _, _ -> 0 },
                method(wide, wide, integer),
                method(wide, wide, integer),
                method(pointer, integer) { stream, values -> stream.describe(segmentOf(values[1])) },
                method(pointer),
            )
            val table = Arena.global().allocate(ValueLayout.ADDRESS, functions.size.toLong())
            functions.forEachIndexed { index, function ->
                table.setAtIndex(ValueLayout.ADDRESS, index.toLong(), function)
            }
            table
        }

        fun of(bytes: NativeBytes): MemorySegment {
            val stream = ByteStream(bytes)
            stream.address.set(ValueLayout.ADDRESS, 0L, table)
            streams[stream.address.address()] = stream
            return stream.address
        }

        private fun method(
            vararg parameters: MemoryLayout,
            action: (ByteStream, Array<Any?>) -> Int = { _, _ -> MISSING },
        ): MemorySegment = Foreign.callback(listOf(pointer) + parameters, integer, FAILED) { values ->
            val stream = streams[segmentOf(values[0]).address()]
            stream?.let { found -> action(found, values) } ?: RELEASED
        }

        private fun segmentOf(value: Any?): MemorySegment = value as? MemorySegment ?: MemorySegment.NULL

        private fun ByteStream.query(values: Array<Any?>): Int {
            val id = segmentOf(values[1]).reinterpret(ID_SIZE)
            val asked = id.toArray(ValueLayout.JAVA_BYTE)
            val isKnown = shapes.any { shape -> shape.contentEquals(asked) }
            if (isKnown) hold()
            val answer = segmentOf(values[0]).takeIf { isKnown } ?: MemorySegment.NULL
            val found = segmentOf(values[2]).reinterpret(ValueLayout.ADDRESS.byteSize())
            found.set(ValueLayout.ADDRESS, 0L, answer)
            return 0.takeIf { isKnown } ?: NO_INTERFACE
        }
    }
}
