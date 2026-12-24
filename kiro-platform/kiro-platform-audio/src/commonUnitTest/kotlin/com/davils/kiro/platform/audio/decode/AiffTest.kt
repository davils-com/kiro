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

import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.tag.AudioTag
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.shouldBe

class AiffTest : FunSpec({
    test("plain samples are read, with the texts of the file") {
        val data = bytes {
            big(value = 16_384L, size = 2)
            big(value = -16_384L, size = 2)
            big(value = 0L, size = 2)
            big(value = -32_768L, size = 2)
        }
        val decoder = Waves.decoded(Waves.sourceOf(file(bits = DEPTH, frames = 2, data = data)))
        decoder.info.container shouldBe AudioContainer.Aiff
        decoder.info.format shouldBe AudioFormat(sampleRate = 44_100, channels = 2)
        decoder.info.frames shouldBe 2L
        decoder.info.bitDepth shouldBe DEPTH
        decoder.info.tags[AudioTag.Title] shouldBe "Name"
        decoder.info.tags[AudioTag.Artist] shouldBe "Author"
        decoder.info.tags[AudioTag.Comment] shouldBe "Note"
        decoder.info.tags[AudioTag.Album] shouldBe "Album"
        decoder.samples.toList() shouldBe halves + listOf(0f, -1f)
    }

    context("every coding gives the same samples") {
        val half = 0x3F000000L
        val codings = mapOf(
            "fl32" to pair(first = half, second = half or (1L shl 31), size = 4),
            "FL64" to pair(first = 0.5.toRawBits(), second = (-0.5).toRawBits(), size = 8),
            "in24" to pair(first = 1L shl 22, second = -(1L shl 22), size = 3),
            "in32" to pair(first = 1L shl 30, second = -(1L shl 30), size = 4),
            "twos" to pair(first = 16_384, second = -16_384, size = 2),
            "raw " to pair(first = 0xC0, second = 0x40, size = 1),
            "sowt" to bytes {
                little(value = 16_384L, size = 2)
                little(value = -16_384L, size = 2)
            },
        )
        withTests(codings.keys) { kind ->
            val file = file(bits = DEPTH, frames = 1, data = codings.getValue(kind), kind = kind)
            Waves.samplesOf(file) shouldBe halves
        }
    }

    context("every depth gives the same samples") {
        val depths = listOf(8, 16, 24, 32)
        withTests(depths) { bits ->
            val half = 1L shl bits - 2
            val data = pair(first = half, second = -half, size = bits / Byte.SIZE_BITS)
            Waves.samplesOf(file(bits = bits, frames = 1, data = data)) shouldBe halves
        }
    }

    test("the telephone codings are read") {
        val mu = pair(first = 0x80, second = 0x00, size = 1)
        val a = pair(first = 0xAA, second = 0x2A, size = 1)
        val muLoudest = 32_124 / 32_768f
        val aLoudest = 32_256 / 32_768f
        Waves.samplesOf(file(bits = 8, frames = 1, data = mu, kind = "ulaw")) shouldBe listOf(muLoudest, -muLoudest)
        Waves.samplesOf(file(bits = 8, frames = 1, data = a, kind = "alaw")) shouldBe listOf(aLoudest, -aLoudest)
    }

    test("an unknown coding is not supported") {
        val source = Waves.sourceOf(file(bits = DEPTH, frames = 1, data = ByteArray(2), kind = "ima4"))
        val decoders = AudioDecoders(isAskingSystem = false)
        Waves.reasonOf(source = source, decoders = decoders) shouldBe AudioFailureReason.Unsupported
    }

    test("a file without a shape, without sound or with a broken shape is damaged") {
        val soundless = Bytes.bigChunk(SHAPE, shape(bits = DEPTH, frames = 1))
        val endless = bytes {
            latin(SHAPE)
            big(value = 0x7FFFFFFFL, size = Bytes.WORD)
        }
        Waves.reasonOf(form(Bytes.bigChunk(SOUND, ByteArray(DEPTH)))) shouldBe AudioFailureReason.Damaged
        Waves.reasonOf(form(soundless)) shouldBe AudioFailureReason.Damaged
        Waves.reasonOf(form(Bytes.bigChunk(SHAPE, ByteArray(2)))) shouldBe AudioFailureReason.Damaged
        Waves.reasonOf(form(endless)) shouldBe AudioFailureReason.TooLarge
    }
}) {
    private companion object {
        const val DEPTH: Int = 16
        const val SHAPE: String = "COMM"
        const val SOUND: String = "SSND"
        const val RATE_POWER: Long = 0x400EL
        const val RATE: Long = 44_100L shl 48
        const val GAP: Int = 3
        val halves: List<Float> = listOf(0.5f, -0.5f)

        fun pair(first: Long, second: Long, size: Int): ByteArray = bytes {
            big(value = first, size = size)
            big(value = second, size = size)
        }

        fun shape(bits: Int, frames: Int, kind: String? = null): ByteArray = bytes {
            big(value = 2L, size = 2)
            big(value = frames.toLong(), size = Bytes.WORD)
            big(value = bits.toLong(), size = 2)
            big(value = RATE_POWER, size = 2)
            big(value = RATE, size = Long.SIZE_BYTES)
            kind?.let { name ->
                latin(name)
                of(0, 0)
            }
        }

        fun form(content: ByteArray): ByteArray = Bytes.bigChunk("FORM", "AIFF".encodeToByteArray() + content)

        fun file(bits: Int, frames: Int, data: ByteArray, kind: String? = null): ByteArray {
            val tag = TagBytes.tag(version = 4, body = TagBytes.frame("TALB", TagBytes.text("Album")))
            val sound = bytes {
                big(value = GAP.toLong(), size = Bytes.WORD)
                skip(Bytes.WORD + GAP)
                add(data)
            }
            return form(
                Bytes.bigChunk("NAME", "Name".encodeToByteArray()) +
                    Bytes.bigChunk("AUTH", "Author".encodeToByteArray()) +
                    Bytes.bigChunk("ANNO", "Note".encodeToByteArray()) +
                    Bytes.bigChunk(SHAPE, shape(bits = bits, frames = frames, kind = kind)) +
                    Bytes.bigChunk(SOUND, sound) +
                    Bytes.bigChunk("ID3 ", tag),
            )
        }
    }
}
