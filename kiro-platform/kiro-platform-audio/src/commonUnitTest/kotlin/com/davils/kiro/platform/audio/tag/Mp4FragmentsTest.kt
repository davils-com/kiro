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

package com.davils.kiro.platform.audio.tag

import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.tag.internal.Mp4Fragments
import com.davils.kiro.platform.audio.tag.internal.Mp4Tags
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

class Mp4FragmentsTest : FunSpec({
    test("a head without samples of its own tells how long all fragments last") {
        lengthOf(movie = clock(FIVE * SECOND)) shouldBe FIVE.seconds
        lengthOf(movie = longClock(FIVE * SECOND)) shouldBe FIVE.seconds
    }

    test("a head with the first samples tells how long those last") {
        lengthOf(movie = clock(FIVE * SECOND), runs = 1L) shouldBe null
        lengthOf(movie = clock(FIVE * SECOND), runs = null) shouldBe null
    }

    test("a length of all fragments is told beside them") {
        lengthOf(movie = clock(0L), whole = whole(FIVE * SECOND)) shouldBe FIVE.seconds
        lengthOf(movie = clock(SECOND), whole = whole(FIVE * SECOND)) shouldBe FIVE.seconds
        lengthOf(movie = clock(SECOND), whole = longWhole(FIVE * SECOND), runs = 1L) shouldBe FIVE.seconds
        lengthOf(movie = clock(SECOND), whole = longWhole(DAYS * SECOND)) shouldBe DAYS.seconds
    }

    test("a length nobody knew when the head was written stays unknown") {
        listOf(0L, UNKNOWN).forEach { length ->
            lengthOf(movie = clock(length)) shouldBe null
            lengthOf(movie = clock(length), whole = whole(length)) shouldBe null
            lengthOf(movie = clock(FIVE * SECOND), whole = whole(length)) shouldBe FIVE.seconds
        }
        lengthOf(movie = longClock(-1L), whole = longWhole(-1L)) shouldBe null
    }

    test("a head that is no head and a time without an end tell nothing") {
        lengthOf(movie = null, whole = whole(FIVE * SECOND)) shouldBe null
        lengthOf(movie = ByteArray(Bytes.WORD), whole = whole(FIVE * SECOND)) shouldBe null
        lengthOf(movie = clock(length = FIVE, rate = 0L), whole = whole(FIVE)) shouldBe null
        lengthOf(movie = clock(0L), whole = ByteArray(Bytes.WORD)) shouldBe null
        lengthOf(movie = longClock(length = Long.MAX_VALUE, rate = 1L)) shouldBe null
    }

    test("a film without a sound has no samples to look for") {
        val file = Bytes.box("mvhd", clock(FIVE * SECOND)) + Bytes.box("mvex", ByteArray(0))
        val fragments = fragmentsOf(file).shouldNotBeNull()
        fragments.length.shouldBeNull()
    }

    test("a file whose samples lie in one piece is in no fragments") {
        fragmentsOf(Bytes.box("mvhd", clock(FIVE * SECOND)) + track(runs = 1L)).shouldBeNull()
    }
}) {
    private companion object {
        const val SECOND: Long = 1_000L
        const val FIVE: Long = 5L
        const val UNKNOWN: Long = 0xFFFFFFFFL
        const val HEAD: Int = 2 * Bytes.WORD

        val DAYS: Long = 2_000.hours.inWholeSeconds

        fun clock(length: Long, rate: Long = SECOND): ByteArray = bytes {
            skip(HEAD + Bytes.WORD)
            big(value = rate, size = Bytes.WORD)
            big(value = length, size = Bytes.WORD)
        }

        fun longClock(length: Long, rate: Long = SECOND): ByteArray = bytes {
            of(1)
            skip(Bytes.WORD - 1 + 2 * Long.SIZE_BYTES)
            big(value = rate, size = Bytes.WORD)
            big(value = length, size = Long.SIZE_BYTES)
        }

        fun whole(length: Long): ByteArray = bytes {
            skip(Bytes.WORD)
            big(value = length, size = Bytes.WORD)
        }

        fun longWhole(length: Long): ByteArray = bytes {
            of(1)
            skip(Bytes.WORD - 1)
            big(value = length, size = Long.SIZE_BYTES)
        }

        fun track(runs: Long?): ByteArray {
            val sample = Bytes.box("stsd", ByteArray(HEAD) + Bytes.box("mp4a", ByteArray(Bytes.WORD)))
            val times = runs?.let { count -> Bytes.box("stts", whole(count)) } ?: ByteArray(0)
            val table = Bytes.box("stbl", sample + times)
            return Bytes.box("trak", Bytes.box("mdia", Bytes.box("minf", table)))
        }

        suspend fun lengthOf(movie: ByteArray?, whole: ByteArray? = null, runs: Long? = 0L): Duration? {
            val head = movie?.let { film -> Bytes.box("mvhd", film) } ?: ByteArray(0)
            val extent = whole?.let { length -> Bytes.box("mehd", length) } ?: ByteArray(0)
            val fragments = fragmentsOf(head + Bytes.box("mvex", extent) + track(runs))
            return fragments.shouldNotBeNull().length
        }

        suspend fun fragmentsOf(head: ByteArray): Mp4Fragments? {
            val source = Waves.sourceOf(Bytes.box("moov", head))
            return source.open().use { reader -> Mp4Tags.of(ByteFeed(reader)).fragments }
        }
    }
}
