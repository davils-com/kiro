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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

private const val PROBE_BYTES: Long = 40L

private const val BUFFER_BYTES: Long = 112L

private const val BUFFER_PLACE: Long = 16L

private const val OFFSET_PLACE: Long = 24L

private const val SIZE_PLACE: Long = 32L

private const val WANTED: Long = 13_746L

private const val FORMER: Long = 2_146L

private const val SIZE: Int = 16

class PulledBytesTest : FunSpec({
    fun Arena.buffer(at: Long): MemorySegment {
        val buffer = allocate(BUFFER_BYTES, Long.SIZE_BYTES.toLong())
        PulledBytes.mark(buffer, at)
        return buffer
    }

    fun Arena.probe(buffer: MemorySegment): MemorySegment {
        val probe = allocate(PROBE_BYTES, Long.SIZE_BYTES.toLong())
        probe.set(ValueLayout.ADDRESS, BUFFER_PLACE, buffer)
        probe.set(ValueLayout.JAVA_LONG, OFFSET_PLACE, WANTED)
        probe.set(ValueLayout.JAVA_INT, SIZE_PLACE, SIZE)
        return probe
    }

    test("bytes belong to a pull only when they come from its place") {
        Arena.ofConfined().use { arena ->
            PulledBytes(arena.probe(arena.buffer(WANTED))).isCurrent shouldBe true
            PulledBytes(arena.probe(arena.buffer(FORMER))).isCurrent shouldBe false
            PulledBytes(arena.probe(arena.buffer(-1L))).isCurrent shouldBe true
        }
    }

    test("a pull tells its place and size and takes other bytes") {
        Arena.ofConfined().use { arena ->
            val probe = arena.probe(arena.buffer(FORMER))
            val pulled = PulledBytes(probe)
            val renewed = arena.buffer(WANTED)
            pulled.offset shouldBe WANTED
            pulled.size shouldBe SIZE.toLong()
            pulled.buffer = renewed
            pulled.buffer.address() shouldBe renewed.address()
            pulled.isCurrent shouldBe true
        }
    }
})
