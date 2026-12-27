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
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.nio.ByteBuffer

private const val PLACE: Long = 3

private const val ROOM: Int = 4

private val content: ByteArray = byteArrayOf(1, 2, 3, 4, 5)

private fun bytesOf(): NativeBytes = NativeBytes(size = content.size.toLong()) { at, into, offset, length ->
    val start = at.toInt()
    val count = minOf(a = length, b = content.size - start)
    val _ = content.copyInto(
        destination = into,
        destinationOffset = offset,
        startIndex = start,
        endIndex = start + count,
    )
    count
}

private fun read(bytes: MediaBytes, at: Long, size: Int): Pair<Int, List<Byte>> {
    val memory = ByteBuffer.allocateDirect(size)
    val count = bytes.read(at = at, into = memory)
    return count to List(size, memory::get)
}

class MediaBytesTest : FunSpec({
    test("Windows gets the bytes of its place, and none at the end") {
        val bytes = MediaBytes(bytesOf())
        read(bytes = bytes, at = 0, size = 2) shouldBe (2 to content.take(2))
        read(bytes = bytes, at = PLACE, size = ROOM) shouldBe (2 to content.takeLast(2) + listOf<Byte>(0, 0))
        read(bytes = bytes, at = content.size.toLong(), size = 1) shouldBe (0 to listOf<Byte>(0))
    }

    test("a place that is none, a broken source and closed bytes give nothing and throw nothing") {
        read(bytes = MediaBytes(bytesOf()), at = -1, size = 1).first shouldBe -1
        val broken = NativeBytes(size = 1) { _, _, _, _ -> error("Broken") }
        read(bytes = MediaBytes(broken), at = 0, size = 1).first shouldBe -1
        val closed = bytesOf()
        closed.close()
        read(bytes = MediaBytes(closed), at = 0, size = 1).first shouldBe -1
    }
})
