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
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.fixture.OggWriter
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.fixture.TinyVorbis
import com.davils.kiro.platform.audio.fixture.TinyVorbis.evenBook
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class VorbisLimitsTest : FunSpec({
    test("a tiny sound has the frames its packets give") {
        val sound = Waves.decoded(Waves.sourceOf(TinyVorbis.file { sounds(isLoud = true) }))
        sound.info.frames shouldBe LENGTH
        sound.samples.size.toLong() shouldBe LENGTH
        sound.samples.toList() shouldNotContain Float.NaN
    }

    test("a packet that goes over several pages is one packet") {
        val texts = TagBytes.comments("TITLE=" + "a".repeat(OggWriter.FULL * OggWriter.FULL * 2))
        val file = TinyVorbis.file(texts = texts) { sounds(isLoud = true) }
        val sound = Waves.decoded(Waves.sourceOf(file))
        sound.info.tags[AudioTag.Title]?.length shouldBe Limits.TEXT
        sound.samples.size.toLong() shouldBe LENGTH
    }

    test("many books together are refused like a single large one") {
        val setup = TinyVorbis.setupOf(books = 8) { repeat(8) { evenBook(entries = 1L shl 17, size = 17L) } }
        Waves.reasonOf(TinyVorbis.file(setup) { sounds(isLoud = false) }) shouldBe AudioFailureReason.TooLarge
    }

    test("the books of a chain are held to a limit together, and a new start begins to count anew") {
        val setup = TinyVorbis.setup(lowest = 0L, step = 0L, more = 1) { evenBook(entries = 1L shl 18, size = 18L) }
        val link = TinyVorbis.file(setup) { sounds(isLoud = false) }
        val links = Limits.CHAIN shr 18
        val short = Waves.sourceOf(chainOf(link = link, count = links / 2 + 1))
        Waves.open(short).use { decoder ->
            val first = Waves.rest(decoder)
            decoder.finds(0L)
            Waves.rest(decoder).size shouldBe first.size
        }
        Waves.open(Waves.sourceOf(chainOf(link = link, count = links + 1))).use { decoder ->
            val error = shouldThrow<AudioException> { Waves.rest(decoder) }
            error.failure.reason shouldBe AudioFailureReason.TooLarge
        }
    }

    test("a book with values that are no numbers is damaged, and the largest number stays one") {
        val endless = TinyVorbis.setup(lowest = 0L, step = TinyVorbis.numberOf(200))
        Waves.reasonOf(TinyVorbis.file(endless) { sounds(isLoud = true) }) shouldBe AudioFailureReason.Damaged
        val loud = TinyVorbis.setup(lowest = 0L, step = TinyVorbis.numberOf(127))
        val samples = Waves.samplesOf(TinyVorbis.file(loud) { sounds(isLoud = true) })
        samples.all { sample -> sample in -LOUDEST..LOUDEST } shouldBe true
    }

    test("a place that cannot be true is not believed, and nobody searches for it") {
        val file = TinyVorbis.file {
            repeat(PAGES) { index -> empty(index) }
            page(lacing = listOf(1), body = ByteArray(1), place = 1L shl 50, flags = OggWriter.LAST)
        }
        Waves.open(Waves.sourceOf(file)).use { decoder ->
            decoder.info.frames.shouldBeNull()
            val place = 1L shl 40
            measureTime { decoder.finds(place) } shouldBeLessThan 5.seconds
            val block = decoder.read()
            block.getOrNull().shouldBeNull()
        }
    }

    test("packets that never name a place are damaged before they pile up") {
        val file = TinyVorbis.file { repeat(PAGES) { page(lacing = List(OggWriter.FULL) { 0 }, body = ByteArray(0)) } }
        Waves.reasonOf(file) shouldBe AudioFailureReason.Damaged
    }

    test("a packet that never ends is too large") {
        val body = ByteArray(OggWriter.FULL * OggWriter.FULL)
        val lacing = List(OggWriter.FULL) { OggWriter.FULL }
        val file = TinyVorbis.file {
            repeat(520) { index ->
                val flags = minOf(a = index, b = OggWriter.CONTINUED)
                page(lacing = lacing, body = body, flags = flags)
            }
        }
        Waves.reasonOf(file) shouldBe AudioFailureReason.TooLarge
    }

    test("a page full of marks is searched once") {
        val mark = "OggS".encodeToByteArray() + byteArrayOf(0, -1, -1)
        val body = ByteArray(OggWriter.FULL * OggWriter.FULL - 1) { index -> mark[index % mark.size] }
        val lacing = List(OggWriter.FULL - 1) { OggWriter.FULL } + (OggWriter.FULL - 1)
        val file = TinyVorbis.file {
            repeat(PAGES) { index -> page(lacing = lacing, body = body, place = index * 32L) }
            page(lacing = listOf(1), body = ByteArray(1), place = PAGES * 32L, flags = OggWriter.LAST)
        }
        val time = measureTime {
            Waves.open(Waves.sourceOf(file)).use { decoder ->
                repeat(10) { index -> decoder.finds(index * 100L) }
            }
        }
        time shouldBeLessThan 5.seconds
    }
}) {
    private companion object {
        const val PAGES: Int = 40
        const val COUNT: Int = 6
        const val LOUDEST: Float = (1L shl 31).toFloat()
        const val LENGTH: Long = TinyVorbis.FRAMES * (COUNT - 1L)

        suspend fun AudioDecoder.finds(frame: Long) {
            val moved = seek(frame)
            moved.getOrNull().shouldNotBeNull()
        }

        fun OggWriter.sounds(isLoud: Boolean) {
            repeat(COUNT) { index ->
                val place = index * TinyVorbis.FRAMES.toLong()
                packet(content = TinyVorbis.sound(isLoud), place = place, isLast = index == COUNT - 1)
            }
        }

        fun chainOf(link: ByteArray, count: Int): ByteArray =
            ByteArray(link.size * count) { index -> link[index % link.size] }

        fun OggWriter.empty(index: Int) {
            val flags = minOf(a = index, b = OggWriter.CONTINUED)
            page(lacing = listOf(OggWriter.FULL), body = ByteArray(OggWriter.FULL), place = 0L, flags = flags)
        }
    }
}
