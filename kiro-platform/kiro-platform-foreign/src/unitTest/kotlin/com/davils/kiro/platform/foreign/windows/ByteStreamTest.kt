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

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

private const val SIZE: Long = 100L
private const val PIECE: Int = 60
private const val READ: Int = 3
private const val WRITE: Int = 4
private const val SEEK: Int = 5
private const val STAT: Int = 12
private const val DESCRIPTION: Long = 80L
private const val SIZE_PLACE: Long = 16L
private const val START: Long = 90L
private const val STREAM: String = "0000000C-0000-0000-C000-000000000046"
private const val OTHER: String = "2CD2D921-C447-44A7-A13C-4ADABFC247E3"

class ByteStreamTest : FunSpec({
    fun bytes(): NativeBytes = NativeBytes(SIZE) { at, into, offset, length ->
        val count = minOf(a = length.toLong(), b = SIZE - at).toInt()
        repeat(count) { index -> into[offset + index] = (at + index).toByte() }
        count
    }

    fun numberIn(memory: MemorySegment): Int = memory.get(ValueLayout.JAVA_INT, 0L)

    test("Windows reads the bytes from any place and learns their size") {
        val stream = ComObject.of(ByteStream.of(bytes()))
        Arena.ofConfined().use { arena ->
            val into = arena.allocate(PIECE.toLong())
            val done = arena.allocate(ValueLayout.JAVA_INT)
            stream.call(READ, into, PIECE, done)
            numberIn(done) shouldBe PIECE
            stream.call(READ, into, PIECE, done)
            numberIn(done) shouldBe SIZE.toInt() - PIECE
            into.get(ValueLayout.JAVA_BYTE, 0L) shouldBe PIECE.toByte()
            val place = arena.allocate(ValueLayout.JAVA_LONG)
            stream.call(SEEK, START, 0, place)
            place.get(ValueLayout.JAVA_LONG, 0L) shouldBe START
            stream.call(SEEK, -1L, 1, place)
            stream.call(SEEK, -SIZE, 2, place)
            place.get(ValueLayout.JAVA_LONG, 0L) shouldBe 0L
            stream.call(SEEK, 1L, 0, MemorySegment.NULL)
            stream.call(READ, into, 1, MemorySegment.NULL)
            into.get(ValueLayout.JAVA_BYTE, 0L) shouldBe 1
            val description = arena.allocate(DESCRIPTION, SIZE_PLACE)
            stream.call(STAT, description, 0)
            description.get(ValueLayout.JAVA_LONG, SIZE_PLACE) shouldBe SIZE
        }
        stream.close()
    }

    test("a stream answers only what it is and refuses to be written") {
        val address = ByteStream.of(bytes())
        val stream = ComObject.of(address)
        Arena.ofConfined().use { arena ->
            val same = stream.ask(0, ComObject.idOf(arena, STREAM))
            same.address shouldBe address
            shouldThrow<IllegalStateException> { stream.ask(0, ComObject.idOf(arena, OTHER)) }
            shouldThrow<IllegalStateException> { stream.call(SEEK, -1L, 0, MemorySegment.NULL) }
            shouldThrow<IllegalStateException> { stream.call(SEEK, 0L, READ, MemorySegment.NULL) }
            shouldThrow<IllegalStateException> { stream.call(WRITE, arena.allocate(1L), 1, MemorySegment.NULL) }
            same.close()
            stream.call(SEEK, 0L, 0, MemorySegment.NULL)
        }
        stream.close()
    }

    test("a source that breaks fails the read") {
        val bytes = NativeBytes(SIZE) { _, _, _, _ -> error("Gone") }
        val stream = ComObject.of(ByteStream.of(bytes))
        Arena.ofConfined().use { arena ->
            shouldThrow<IllegalStateException> { stream.call(READ, arena.allocate(1L), 1, MemorySegment.NULL) }
        }
        bytes.lostAt shouldBe 0L
        stream.close()
    }
})
