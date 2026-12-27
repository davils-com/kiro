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
import com.davils.kiro.platform.audio.decode.internal.mpeg.MpegHead
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.Heard
import com.davils.kiro.platform.audio.fixture.OggPages
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val JOINT: String = "joint.mp3"
private const val PICTURE: Int = 60_000
private const val GAP: Int = 53
private const val APE_REST: Int = 8
private const val OLD: Int = 128
private const val LONG_GAP: Int = 1_100_000
private const val STREAM: Long = 9L

private val joint: ByteArray = Sounds.bytesOf(JOINT)

private fun placesOf(file: ByteArray): List<Int> {
    val first = file.indices.first { at -> next(file, at)?.let { place -> next(file, place) } != null }
    val places = generateSequence(first) { at -> next(file, at) }
    return places.toList()
}

private fun next(file: ByteArray, at: Int): Int? {
    val head = file.takeIf { at + Bytes.WORD <= file.size }?.let { bytes -> MpegHead.of(bytes = bytes, start = at) }
    return head?.run { size + at }
}

private val start: Int = placesOf(joint).first()

private val picture: ByteArray =
    ByteArray(PICTURE) { index -> joint[start + index % GAP].takeIf { index >= GAP && index % GAP < Bytes.WORD } ?: 0 }

private fun apeEnd(size: Int, flags: Long): ByteArray = bytes {
    latin("APETAGEX")
    little(value = 2_000L, size = Bytes.WORD)
    little(value = size.toLong(), size = Bytes.WORD)
    little(value = 1L, size = Bytes.WORD)
    little(value = flags, size = Bytes.WORD)
    skip(APE_REST)
}

private val ape: ByteArray = bytes {
    val size = picture.size + 32
    add(apeEnd(size = size, flags = 0xA0000000))
    add(picture)
    add(apeEnd(size = size, flags = 0x80000000))
}

private val old: ByteArray = "TAGA title".encodeToByteArray().copyOf(OLD)

private val behind: Map<String, ByteArray> = mapOf(
    "an APE tag" to ape,
    "an APE tag and an ID3v1 tag" to ape + old,
    "an ID3v1 tag" to old,
    "a picture without a tag" to picture,
    "a few zeros" to ByteArray(GAP),
)

private val between: Map<String, ByteArray> = mapOf(
    "an ID3v2 tag" to TagBytes.tag(version = 3, body = picture),
    "an ID3v2 tag of more than a mebibyte" to TagBytes.tag(version = 3, body = ByteArray(LONG_GAP)),
    "an APE tag" to ape,
    "a few zeros" to ByteArray(GAP),
)

private val others: List<String> = listOf("mono.mp3", "half.mp3")

private val lengths: List<String> = others + JOINT + "low.mp3" + "variable.mp3"

class TrailingTest : FunSpec({
    context("what lies behind an MP3 is not heard") {
        withTests(nameFn = { [name, _] -> name }, behind.toList()) { [_, rest] ->
            val alone = Heard.of(joint)
            val heard = Heard.of(joint + rest)
            heard.reason.shouldBeNull()
            heard.samples shouldBe alone.samples
        }
    }

    test("a tag behind an MP3 does not make it longer") {
        lengths.forEach { name ->
            val file = Sounds.bytesOf(name)
            val alone = Waves.open(Waves.sourceOf(file)).use { decoder -> decoder.info.length }
            listOf(ape, old, ape + old).forEach { rest ->
                Waves.open(Waves.sourceOf(file + rest)).use { decoder -> decoder.info.length shouldBe alone }
            }
        }
    }

    context("two songs in one file are both heard as a whole") {
        withTests(nameFn = { [name, _] -> name }, between.toList()) { [_, rest] ->
            val alone = Heard.of(joint)
            val heard = Heard.of(joint + rest + joint)
            heard.reason.shouldBeNull()
            heard.samples.size shouldBe alone.samples.size * 2
        }
    }

    test("a single damaged frame does not end an MP3") {
        val file = Sounds.bytesOf("long.mp3")
        val whole = Heard.of(file)
        val places = placesOf(file)
        val place = places[places.size / 2]
        val head = MpegHead.of(bytes = file, start = place).shouldNotBeNull()
        file.fill(element = 0, fromIndex = place, toIndex = place + Bytes.WORD)
        val heard = Heard.of(file)
        heard.reason.shouldBeNull()
        whole.samples.size - heard.samples.size shouldBe head.frames * head.channels
    }

    test("an MP3 whose sound is lost for more than a mebibyte ends with a failure") {
        val alone = Heard.of(joint)
        val heard = Heard.of(joint + ByteArray(LONG_GAP) + joint)
        heard.reason shouldBe AudioFailureReason.Damaged
        heard.samples shouldBe alone.samples
    }

    context("an MP3 that goes on in another shape is heard up to there and ends with a failure") {
        withTests(others) { name ->
            val long = Sounds.bytesOf("long.mp3")
            val alone = Heard.of(long)
            val heard = Heard.of(long + Sounds.bytesOf(name))
            heard.reason shouldBe AudioFailureReason.Unsupported
            heard.samples.size shouldBe alone.samples.size
        }
    }

    test("a FLAC file that ends between two frames is damaged") {
        val file = Sounds.bytesOf("plain.flac")
        val whole = Heard.of(file)
        val starts = (0..<file.size - 1).filter { at -> file[at] == FULL && file[at + 1] == SYNC }
        val cuts = starts.drop(1).map { at -> Heard.of(file.copyOf(at)) }
        cuts.isEmpty() shouldBe false
        cuts.forEach { cut ->
            cut.reason shouldBe AudioFailureReason.Damaged
            (cut.samples.size < whole.samples.size) shouldBe true
        }
    }

    test("a FLAC sound in Ogg that ends behind its head is damaged") {
        val file = Sounds.bytesOf("packed.oga")
        val starts = OggPages.startsOf(file)
        Heard.of(file.copyOf(starts[2])).reason shouldBe AudioFailureReason.Damaged
    }

    context("the links of an Ogg chain") {
        val first = Sounds.bytesOf("stereo.ogg")
        val second = OggPages.renumbered(file = first, stream = STREAM)

        test("are all heard with foreign bytes between them") {
            val once = Heard.of(first)
            val heard = Heard.of(first + ByteArray(GAP) + second)
            heard.reason.shouldBeNull()
            heard.samples.size shouldBe once.samples.size * 2
        }

        test("end with a failure when the head of one is damaged") {
            val once = Heard.of(first)
            second[GAP] = (second[GAP] + 1).toByte()
            val heard = Heard.of(first + second)
            heard.reason shouldBe AudioFailureReason.Damaged
            heard.samples shouldBe once.samples
        }

        test("end as usual before a few foreign bytes") {
            Heard.of(first + old).reason.shouldBeNull()
        }
    }
}) {
    private companion object {
        const val FULL: Byte = -1
        const val SYNC: Byte = -8
    }
}
