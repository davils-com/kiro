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

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import java.lang.foreign.Arena
import java.lang.foreign.ValueLayout
import java.util.concurrent.atomic.AtomicInteger

private const val SIZE: Long = 200_000L
private const val PIECE: Long = 60L
private const val STEP: Int = 7_001

class NativeBytesTest : FunSpec({
    val file = ByteArray(SIZE.toInt()) { index -> (index * STEP).toByte() }

    test("native code reads the source through a handle, until it is closed") {
        val bytes = NativeBytes(SIZE) { at, into, offset, length ->
            val place = at.toInt()
            val count = minOf(a = length, b = STEP, c = file.size - place)
            System.arraycopy(file, place, into, offset, count)
            count.takeIf { found -> found > 0 } ?: -1
        }
        NativeBytes.of(bytes.handle) shouldBeSameInstanceAs bytes
        Arena.ofConfined().use { arena ->
            val into = arena.allocate(SIZE)
            bytes.read(at = 0L, into = into) shouldBe SIZE
            into.toArray(ValueLayout.JAVA_BYTE) shouldBe file
            val start = SIZE - PIECE
            bytes.read(at = start, into = into) shouldBe PIECE
            val read = into.asSlice(0L, PIECE).toArray(ValueLayout.JAVA_BYTE)
            read.toList() shouldBe file.drop(start.toInt())
            bytes.read(at = SIZE, into = into) shouldBe 0
        }
        bytes.lostAt.shouldBeNull()
        bytes.close()
        NativeBytes.of(bytes.handle).shouldBeNull()
        Arena.ofConfined().use { arena -> bytes.read(at = 0L, into = arena.allocate(PIECE)) shouldBe -1 }
        bytes.lostAt.shouldBeNull()
    }

    test("many small readings ask the source once") {
        val asked = AtomicInteger()
        val bytes = NativeBytes(SIZE) { _, _, _, length ->
            val _ = asked.incrementAndGet()
            length
        }
        Arena.ofConfined().use { arena ->
            val into = arena.allocate(PIECE)
            repeat(STEP / PIECE.toInt()) { index -> bytes.read(at = index * PIECE, into = into) shouldBe PIECE }
        }
        asked.get() shouldBe 1
        bytes.close()
    }

    test("a source that breaks is reported after the native call") {
        val bytes = NativeBytes(SIZE) { _, _, _, _ -> error("Gone") }
        Arena.ofConfined().use { arena -> bytes.read(at = PIECE, into = arena.allocate(PIECE)) shouldBe -1 }
        bytes.lostAt shouldBe PIECE
        bytes.close()
    }

    test("a source that gives more bytes than it was asked for is broken") {
        val bytes = NativeBytes(SIZE) { _, _, _, length -> length + 1 }
        Arena.ofConfined().use { arena -> bytes.read(at = 0L, into = arena.allocate(PIECE)) shouldBe -1 }
        bytes.lostAt shouldBe 0L
        bytes.close()
    }

    test("a source that ends early gives what it has") {
        val bytes = NativeBytes(SIZE) { at, _, _, _ -> PIECE.toInt().takeIf { at == 0L } ?: -1 }
        Arena.ofConfined().use { arena -> bytes.read(at = 0L, into = arena.allocate(SIZE)) shouldBe PIECE }
        bytes.lostAt.shouldBeNull()
        bytes.close()
    }

    test("a place before the start is no failure of the source") {
        val bytes = NativeBytes(SIZE) { _, _, _, _ -> error("Nobody asks") }
        Arena.ofConfined().use { arena -> bytes.read(at = -1L, into = arena.allocate(PIECE)) shouldBe -1 }
        bytes.lostAt.shouldBeNull()
        bytes.close()
    }
})
