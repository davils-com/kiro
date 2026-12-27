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

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.tag.internal.Mp4Tags
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class Mp4CutTest : FunSpec({
    test("the numbers of iTunes name what the encoder added") {
        cut(gapless = GAPLESS) shouldBe (PRIMING to exact)
        cut(gapless = GAPLESS, edit = edit(LEAD to COUNT)) shouldBe (PRIMING to exact)
    }

    test("a sound that plays at twice its rate has twice the frames before it") {
        cut(gapless = GAPLESS, rate = RATE / 2) shouldBe (2 * PRIMING to exact * 2)
    }

    test("an edit names them too, to the frame even where the film counts in milliseconds") {
        val odd = LEAD + COUNT + ODD
        val length = ((COUNT + ODD).toDouble() / RATE).seconds
        cut(edit = edit(LEAD to MILLIS), length = odd, movie = SECOND) shouldBe (LEAD to length)
        cut(edit = edit(LEAD to 0L), length = odd, movie = SECOND) shouldBe (LEAD to length)
        cut(edit = edit(LEAD to MILLIS), movie = SECOND) shouldBe (LEAD to exact)
    }

    test("an edit may be long, and an empty one before it is passed over") {
        cut(edit = longEdit(LEAD to COUNT)) shouldBe (LEAD to exact)
        cut(edit = edit(empty, LEAD to COUNT)) shouldBe (LEAD to exact)
        cut(edit = longEdit(empty, LEAD to COUNT)) shouldBe (LEAD to exact)
    }

    test("a sound in fragments ends with its samples, as its edit may know the first of them only") {
        cut(edit = edit(LEAD to 0L), isInFragments = true) shouldBe (LEAD to null)
        cut(edit = edit(LEAD to COUNT), isInFragments = true) shouldBe (LEAD to null)
        cut(edit = edit(LEAD to LENGTH - LEAD), isInFragments = true) shouldBe (LEAD to null)
        cut(edit = edit(LEAD to 2 * LENGTH), isInFragments = true) shouldBe (LEAD to null)
        cut(gapless = GAPLESS, edit = edit(LEAD to 0L), isInFragments = true) shouldBe (LEAD to null)
        cut(gapless = GAPLESS, isInFragments = true) shouldBe null
    }

    test("a film without a length still counts in its own time") {
        val long = LEAD + FIVE * RATE
        listOf(0L, UNKNOWN).forEach { length ->
            val movie = clock(rate = SECOND, length = length)
            val media = clock(rate = RATE, length = long + LENGTH)
            cutOf(head = media, edit = edit(LEAD to FIVE * SECOND), movie = movie) shouldBe (LEAD to FIVE.seconds)
        }
    }

    test("a film without a time of its own does not shorten the sound") {
        val media = clock(rate = RATE, length = LEAD + COUNT)
        val movies = listOf(null, clock(rate = 0, length = 1L), ByteArray(Bytes.WORD))
        movies.forEach { movie ->
            cutOf(head = media, edit = edit(LEAD to ODD), movie = movie) shouldBe (LEAD to exact)
        }
    }

    test("only the beginning of the text of iTunes is looked at") {
        cut(gapless = GAPLESS + " 0".repeat(Limits.TEXT)) shouldBe (PRIMING to exact)
        cut(gapless = " ".repeat(Limits.TEXT) + GAPLESS) shouldBe null
    }

    test("a sound of several edits stays as it is") {
        cut(edit = edit(LEAD to ODD, PRIMING to ODD)) shouldBe null
    }

    test("numbers that do not fit the sound are left out") {
        val files = listOf(
            " 00000000 00000840 0000014C 00000000000FFFFF",
            " 00000000 00000840 0000014C 0000000000000000",
            " 00000000 FFFFFFFFFFFFFFFF 0 0000000000002274",
            " 00000000 00000840 0000014C kiro",
            " 00000000 00000840",
        )
        files.forEach { gapless -> cut(gapless = gapless) shouldBe null }
        cut(edit = edit(LENGTH to COUNT)) shouldBe null
        cut(edit = ByteArray(Bytes.WORD)) shouldBe null
        cut() shouldBe null
    }

    test("a sound without a length or without a rate stays as it is") {
        cut(gapless = GAPLESS, length = 0L) shouldBe null
        cut(gapless = GAPLESS, length = UNKNOWN) shouldBe null
        cut(gapless = GAPLESS, rate = 0) shouldBe null
        cutOf(head = ByteArray(Bytes.WORD), gapless = GAPLESS) shouldBe null
    }
}) {
    private companion object {
        const val RATE: Int = 44_100
        const val SECOND: Int = 1_000
        const val MILLIS: Long = 200L
        const val LENGTH: Long = 11_264L
        const val COUNT: Long = 8_820L
        const val PRIMING: Long = 2_112L
        const val LEAD: Long = 1_024L
        const val ODD: Long = 11L
        const val FIVE: Long = 5L
        const val UNKNOWN: Long = 0xFFFFFFFFL
        const val HEAD: Int = 2 * Bytes.WORD
        const val GAPLESS: String = " 00000000 00000840 0000014C 0000000000002274 00000000 00000000"

        val empty: Pair<Long, Long> = -1L to 4_410L
        val exact: Duration = MILLIS.milliseconds

        fun clock(rate: Int, length: Long): ByteArray = bytes {
            skip(HEAD)
            skip(Bytes.WORD)
            big(value = rate.toLong(), size = Bytes.WORD)
            big(value = length, size = Bytes.WORD)
        }

        fun edit(vararg edits: Pair<Long, Long>): ByteArray =
            listed(version = 0, size = Bytes.WORD, edits = edits.toList())

        fun longEdit(vararg edits: Pair<Long, Long>): ByteArray =
            listed(version = 1, size = Long.SIZE_BYTES, edits = edits.toList())

        fun listed(version: Int, size: Int, edits: List<Pair<Long, Long>>): ByteArray = bytes {
            of(version)
            skip(HEAD - 1)
            edits.forEach { [start, count] ->
                big(value = count, size = size)
                big(value = start, size = size)
                skip(Bytes.WORD)
            }
        }

        fun texts(gapless: String): ByteArray {
            val name = Bytes.box("name", ByteArray(Bytes.WORD) + "iTunSMPB".encodeToByteArray())
            val data = Bytes.box("data", ByteArray(HEAD) + gapless.encodeToByteArray())
            val list = Bytes.box("ilst", Bytes.box("----", name + data))
            return Bytes.box("udta", Bytes.box("meta", ByteArray(Bytes.WORD) + list))
        }

        suspend fun cut(
            gapless: String = "",
            edit: ByteArray? = null,
            length: Long = LENGTH,
            rate: Int = RATE,
            movie: Int = RATE,
            isInFragments: Boolean = false,
        ): Pair<Long, Duration?>? = cutOf(
            head = clock(rate = rate, length = length),
            gapless = gapless,
            edit = edit,
            movie = clock(rate = movie, length = 1L),
            isInFragments = isInFragments,
        )

        suspend fun cutOf(
            head: ByteArray,
            gapless: String = "",
            edit: ByteArray? = null,
            movie: ByteArray? = null,
            isInFragments: Boolean = false,
        ): Pair<Long, Duration?>? {
            val sample = Bytes.box("stsd", ByteArray(HEAD) + Bytes.box("mp4a", ByteArray(Bytes.WORD)))
            val media = Bytes.box("mdhd", head) + Bytes.box("minf", Bytes.box("stbl", sample))
            val edits = edit?.let { list -> Bytes.box("edts", Bytes.box("elst", list)) } ?: ByteArray(0)
            val track = Bytes.box("trak", edits + Bytes.box("mdia", media))
            val start = movie?.let { film -> Bytes.box("mvhd", film) } ?: ByteArray(0)
            val more = Bytes.box("mvex", ByteArray(0)).takeIf { isInFragments } ?: ByteArray(0)
            val source = Waves.sourceOf(Bytes.box("moov", start + track + more + texts(gapless)))
            val cut = source.open().use { reader -> Mp4Tags.of(ByteFeed(reader)).cut }
            return cut?.let { found -> found.leadOf(AudioFormat(sampleRate = RATE, channels = 2)) to found.length }
        }
    }
}
