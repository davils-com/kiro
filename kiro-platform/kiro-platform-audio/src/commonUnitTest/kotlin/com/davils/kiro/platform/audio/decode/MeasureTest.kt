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

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.decode.internal.system.measure.Measure
import com.davils.kiro.platform.audio.decode.internal.system.measure.measureOf
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.Shape
import com.davils.kiro.platform.audio.fixture.bytes
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe

private const val HALF_MINUTE: Double = 30.0
private const val COUNT: Int = 1_000
private const val SMALL: Int = 750
private const val DECODER: Int = 13
private const val CONFIG: Int = 5
private const val LONG_SIZE: Long = 1L shl 56

private infix fun Measure.shouldBeLike(other: Measure) {
    bytes shouldBe (other.bytes plusOrMinus 1.0)
}

private fun masterOf(id: Long, content: ByteArray): ByteArray = bytes {
    val digits = id.toHexString().trimStart('0')
    big(value = id, size = digits.length / 2)
    big(value = LONG_SIZE or content.size.toLong(), size = Long.SIZE_BYTES)
    add(content)
}

private fun matroskaOf(codec: String, blocks: List<ByteArray>): ByteArray {
    val sound = masterOf(id = 0xE1, content = masterOf(id = 0x9F, content = byteArrayOf(2)))
    val name = masterOf(id = 0x86, content = codec.encodeToByteArray())
    val tracks = masterOf(id = 0x1654AE6B, content = masterOf(id = 0xAE, content = name + sound))
    val cluster = masterOf(id = 0x1F43B675, content = blocks.reduce(ByteArray::plus))
    val head = masterOf(id = 0x1A45DFA3, content = ByteArray(Bytes.WORD))
    return head + masterOf(id = 0x18538067, content = tracks + cluster)
}

private val blockHead: ByteArray = byteArrayOf(-127, 0, 0)
private val configHead: ByteArray = byteArrayOf(3, -128, 25, 0, 0, 0, 4, 17)

private fun blockOf(vararg content: Int): ByteArray =
    masterOf(id = 0xA3, content = blockHead + content.map(Int::toByte))

private fun configOf(vararg config: Int): ByteArray = bytes {
    latin("esds")
    skip(Bytes.WORD)
    add(configHead)
    skip(DECODER)
    of(CONFIG, config.size, *config)
}

private fun tableOf(name: String): ByteArray = bytes {
    latin(name)
    skip(Bytes.WORD * 2)
    big(value = COUNT.toLong(), size = Bytes.WORD)
}

private val lossless: ByteArray = bytes {
    latin("alac")
    skip(Bytes.WORD)
    big(value = 4_096L, size = Bytes.WORD)
    add(byteArrayOf(0, 16, 40, 10, 14, 2))
    skip(Bytes.WORD * 2 + 2)
    big(value = 44_100L, size = Bytes.WORD)
}

private fun aac(name: String, config: ByteArray, seconds: Double): Shape =
    Shape(name = name, codec = AudioCodec.Aac, bytes = config, one = Measure(seconds = seconds, channels = 2))

private val shapes: List<Shape> = listOf(
    aac(name = "AAC", config = configOf(0x12, 0x10), seconds = 1_024 / 44_100.0),
    aac(name = "mono AAC that may become stereo", config = configOf(0x15, 0x88), seconds = 1_024 / 8_000.0),
    aac(
        name = "AAC with a rate of its own",
        config = configOf(0x17, 0x80, 0x1F, 0x40, 0x10),
        seconds = 1_024 / 16_000.0,
    ),
    aac(name = "unified speech and audio", config = configOf(0xF9, 0x46, 0x40), seconds = 4_096 / 48_000.0),
    Shape(
        name = "AAC without a readable shape",
        codec = AudioCodec.Aac,
        bytes = "esds----------".encodeToByteArray(),
        one = Measure(seconds = 4_096 / 7_350.0, channels = 8),
    ),
    Shape(
        name = "ALAC",
        codec = AudioCodec.Alac,
        bytes = lossless,
        one = Measure(seconds = 4_096 / 44_100.0, channels = 2),
    ),
    Shape(
        name = "Opus",
        codec = AudioCodec.Opus,
        bytes = "dOps".encodeToByteArray() + byteArrayOf(0, 1),
        one = Measure(seconds = 0.12, channels = 1),
    ),
)

private val packets: List<Triple<String, ByteArray, Double>> = listOf(
    Triple(first = "10 ms of speech", second = byteArrayOf(0x00, 0), third = 0.01),
    Triple(first = "60 ms of speech", second = byteArrayOf(0x18, 0), third = 0.06),
    Triple(first = "two times 60 ms", second = byteArrayOf(0x19, 0), third = 0.12),
    Triple(first = "20 ms of both", second = byteArrayOf(0x68, 0), third = 0.02),
    Triple(first = "2.5 ms of music", second = byteArrayOf(-0x80, 0), third = 0.0025),
    Triple(first = "three times 20 ms of music", second = byteArrayOf(-0x65, 3), third = 0.06),
    Triple(first = "never more than 120 ms", second = byteArrayOf(0x1B, 63), third = 0.12),
)

private val unknown: Map<String, ByteArray> = mapOf(
    "an unknown container" to ByteArray(SMALL),
    "another codec in Matroska" to matroskaOf(codec = "A_AAC", blocks = listOf(blockOf(0, 0, 0))).copyOf(SMALL),
)

class MeasureTest : FunSpec({
    context("the length of an Opus packet") {
        withTests(nameFn = { [name, _, _] -> name }, packets) { [_, packet, seconds] ->
            val block = blockOf(0, packet[0].toInt(), packet[1].toInt())
            val file = matroskaOf(codec = "A_OPUS", blocks = List(COUNT) { block })
            measureOf(bytes = file, codec = null) shouldBeLike Measure(seconds = seconds * COUNT, channels = 2)
        }
    }

    test("a block of Matroska with several packets counts each of them") {
        val file = matroskaOf(codec = "A_OPUS", blocks = List(COUNT) { blockOf(2, 1, 1, 0, 0) })
        measureOf(bytes = file, codec = null) shouldBeLike Measure(seconds = 0.24 * COUNT, channels = 2)
    }

    context("the frames of an MP4") {
        withTests(nameFn = { shape -> shape.name }, shapes) { shape ->
            val file = tableOf("stsz") + shape.bytes + tableOf("stz2")
            val measured = measureOf(bytes = file, codec = shape.codec)
            measured.bytes shouldBe (shape.one.bytes * COUNT * 2 plusOrMinus 1.0)
        }
    }

    context("a file that does not tell its length is taken for a long one") {
        withTests(nameFn = { [name, _] -> name }, unknown.toList()) { [_, file] ->
            measureOf(bytes = file, codec = null) shouldBeLike Measure(seconds = HALF_MINUTE, channels = 8)
        }
    }
})
