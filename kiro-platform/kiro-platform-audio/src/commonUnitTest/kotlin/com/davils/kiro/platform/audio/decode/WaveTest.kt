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

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.fixture.UnsizedSource
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class WaveTest : FunSpec({
    test("the telephone codings are read") {
        val mu = byteArrayOf(0x80.toByte(), 0x00, 0xFF.toByte(), 0x7F)
        val muSamples = listOf(32_124 / 32_768f, -32_124 / 32_768f, 0f, 0f)
        val a = byteArrayOf(0xAA.toByte(), 0x2A, 0xD5.toByte(), 0x55)
        val aSamples = listOf(32_256 / 32_768f, -32_256 / 32_768f, 8 / 32_768f, -8 / 32_768f)
        Waves.samplesOf(file(shape = shape(code = 7, bits = 8), data = mu)) shouldBe muSamples
        Waves.samplesOf(file(shape = shape(code = 6, bits = 8), data = a)) shouldBe aSamples
    }

    test("a long file takes its size from the long head") {
        val decoder = Waves.decoded(Waves.sourceOf(long(4L)))
        val halves = halves
        decoder.info.frames shouldBe 1L
        decoder.info.tags[AudioTag.Title] shouldBe "A"
        decoder.samples.toList() shouldBe halves
    }

    test("a long head that leads backwards or behind every file is damaged") {
        val sizes = listOf(-16L, Long.MIN_VALUE, Long.MAX_VALUE)
        sizes.forEach { size -> Waves.reasonOf(long(size)) shouldBe AudioFailureReason.Damaged }
    }

    test("a sound without a frame stays empty when texts follow it") {
        val tags = AudioTags(mapOf(AudioTag.Title to "A title behind no sound"))
        val file = Waves.bytesOf(samples = FloatArray(0), tags = tags)
        val decoder = Waves.decoded(mediaSourceOf(file))
        decoder.info.frames shouldBe 0L
        decoder.info.tags shouldBe tags
        decoder.samples.size shouldBe 0
        val unsized = Waves.decoded(UnsizedSource(file.toByteArray()))
        unsized.info.frames shouldBe 0L
        unsized.samples.size shouldBe 0
    }

    test("a recording whose sizes were never written is read to the end of the file") {
        val sound = file(shape = shape(code = 1, bits = DEPTH), data = ByteArray(0))
        val samples = byteArrayOf(0, 0x40, 0, -0x40)
        val sizes = listOf(0L, sound.size - 8L, UNKNOWN)
        sizes.forEach { size ->
            val head = bytes { little(value = size, size = Bytes.WORD) }
            val open = sound + samples
            head.copyInto(destination = open, destinationOffset = Bytes.WORD)
            Waves.samplesOf(open) shouldBe halves
            val unsized = Waves.decoded(UnsizedSource(open))
            unsized.info.frames.shouldBeNull()
            unsized.samples.toList() shouldBe halves
        }
    }

    test("a file without a shape, without sound or with an unknown coding is refused") {
        val data = ByteArray(DEPTH)
        val shape = shape(code = 1, bits = DEPTH)
        val endless = bytes {
            latin(SHAPE)
            little(value = 0x7FFFFFFFL, size = Bytes.WORD)
        }
        val unknown = file(shape = shape(code = 85, bits = DEPTH), data = data)
        val own = AudioDecoders(isAskingSystem = false)
        Waves.reasonOf(riff(Bytes.littleChunk(DATA, data))) shouldBe AudioFailureReason.Damaged
        Waves.reasonOf(riff(Bytes.littleChunk(SHAPE, shape))) shouldBe AudioFailureReason.Damaged
        Waves.reasonOf(Waves.sourceOf(unknown), own) shouldBe AudioFailureReason.Unsupported
        Waves.reasonOf(riff(endless)) shouldBe AudioFailureReason.TooLarge
    }
}) {
    private companion object {
        val halves: List<Float> = listOf(0.5f, -0.5f)
        const val DEPTH: Int = 16
        const val UNKNOWN: Long = 0xFFFFFFFFL
        const val RATE: Long = 8_000L
        const val SHAPE: String = "fmt "
        const val DATA: String = "data"

        fun shape(code: Int, bits: Int): ByteArray {
            val size = 2L * bits / Byte.SIZE_BITS
            return bytes {
                little(value = code.toLong(), size = 2)
                little(value = 2L, size = 2)
                little(value = RATE, size = Bytes.WORD)
                little(value = RATE * size, size = Bytes.WORD)
                little(value = size, size = 2)
                little(value = bits.toLong(), size = 2)
            }
        }

        fun long(size: Long): ByteArray {
            val head = bytes {
                little(value = 0L, size = Long.SIZE_BYTES)
                little(value = size, size = Long.SIZE_BYTES)
                little(value = 1L, size = Long.SIZE_BYTES)
                skip(Bytes.WORD)
            }
            val tag = TagBytes.tag(version = 4, body = TagBytes.frame("TIT2", TagBytes.text("A")))
            return bytes {
                latin("RF64")
                little(value = UNKNOWN, size = Bytes.WORD)
                latin("WAVE")
                add(Bytes.littleChunk("ds64", head))
                add(Bytes.littleChunk(SHAPE, shape(code = 1, bits = DEPTH)))
                latin(DATA)
                little(value = UNKNOWN, size = Bytes.WORD)
                little(value = 16_384L, size = 2)
                little(value = -16_384L, size = 2)
                add(Bytes.littleChunk("id3 ", tag))
            }
        }

        fun riff(content: ByteArray): ByteArray = Bytes.littleChunk("RIFF", "WAVE".encodeToByteArray() + content)

        fun file(shape: ByteArray, data: ByteArray): ByteArray =
            riff(Bytes.littleChunk(SHAPE, shape) + Bytes.littleChunk(DATA, data))
    }
}
