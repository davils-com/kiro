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

package com.davils.kiro.platform.audio.convert

import com.davils.kiro.platform.audio.convert.internal.WaveHead
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.FakeSource
import com.davils.kiro.platform.audio.fixture.Waves
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class WaveHeadTest : FunSpec({
    val head = WaveHead(format = Waves.format, depth = SampleDepth.Bits24)

    test("a short file is a WAV") {
        val size = 60L
        val bytes = head.of(fileSize = WaveHead.SIZE + size, dataSize = size)
        bytes.size.toLong() shouldBe WaveHead.SIZE
        bytes.latin(index = 0, size = Bytes.WORD) shouldBe "RIFF"
        bytes.little(index = Bytes.WORD, size = Bytes.WORD) shouldBe WaveHead.SIZE + size - 2 * Bytes.WORD
        bytes.little(index = bytes.size - Bytes.WORD, size = Bytes.WORD) shouldBe size
    }

    test("a file of more than four gibibytes is an RF64 that Kiro reads") {
        val size = 6_000_000_000L
        val bytes = head.of(fileSize = WaveHead.SIZE + size, dataSize = size)
        bytes.latin(index = 0, size = Bytes.WORD) shouldBe "RF64"
        val frameSize = Waves.format.channels * SampleDepth.Bits24.bits / Byte.SIZE_BITS
        val source = FakeSource(size = WaveHead.SIZE + size) { at, into, offset, length ->
            val start = at.coerceAtMost(WaveHead.SIZE).toInt()
            val end = minOf(a = start + length, b = bytes.size)
            bytes.copyInto(destination = into, destinationOffset = offset, startIndex = start, endIndex = end)
            (end - start).takeIf { count -> count > 0 } ?: length
        }
        Waves.open(source).use { decoder -> decoder.info.frames shouldBe size / frameSize }
    }
})
