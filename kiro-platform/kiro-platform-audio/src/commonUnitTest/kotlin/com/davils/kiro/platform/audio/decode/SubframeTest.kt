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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.BitReader
import com.davils.kiro.platform.audio.decode.internal.flac.Subframe
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SubframeTest : FunSpec({
    test("the bits that are always zero are added again") {
        val constant = byteArrayOf(0x01, 0x98.toByte())
        val expected = List(SIZE) { 6L }
        read(constant).toList() shouldBe expected
    }

    test("padding, an unknown kind and more zero bits than there are bits are damaged") {
        val broken = listOf(byteArrayOf(-1, 0), byteArrayOf(0x04, 0), byteArrayOf(0x01, 0x04))
        broken.forEach { bytes -> shouldThrow<AudioException> { read(bytes) } }
    }
}) {
    private companion object {
        const val SIZE: Int = 4
        const val DEPTH: Int = 5

        fun read(bytes: ByteArray): LongArray {
            val reader = BitReader(bytes = bytes, start = 0, end = bytes.size)
            return Subframe(reader = reader, size = SIZE).read(DEPTH)
        }
    }
}
