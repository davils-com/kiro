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

package com.davils.kiro.platform.video.decode

import com.davils.kiro.platform.audio.source.MediaKind
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.FilmFacts
import com.davils.kiro.platform.video.fixture.FakeSource
import com.davils.kiro.platform.video.fixture.MatroskaFile
import com.davils.kiro.platform.video.fixture.Mp4File
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val SOUND: Int = 2

private const val PICTURES: Int = 1

private const val WIDE: Int = 1 shl 24

private const val WORD: Int = 4

class FilmFactsTest : FunSpec({
    val told = 6.seconds
    val screen = VideoSize(width = 1_920, height = 1_080)
    val late = Mp4File.edits(1_500, -1, 1, Mp4File.SCALE, 0, 1)
    val pictures = Mp4File.track(kind = "vide", size = screen.width to screen.height)

    suspend fun factsOf(bytes: ByteArray, kind: MediaKind = MediaKind.Mp4): FilmFacts {
        val source = FakeSource(bytes)
        return source.open().use { reader -> FilmFacts.of(reader = reader, kind = kind) }
    }

    fun tracks(vararg sound: ByteArray): ByteArray = MatroskaFile.part(
        "1654AE6B",
        MatroskaFile.track(
            PICTURES,
            PICTURES,
            MatroskaFile.part("E0", MatroskaFile.number("B0", screen.width), MatroskaFile.number("BA", screen.height)),
        ),
        MatroskaFile.track(SOUND, SOUND, *sound),
    )

    test("a plain film has the length the system tells") {
        val facts = factsOf(Mp4File.of(Mp4File.header, pictures, Mp4File.track("soun")))
        facts.lengthOf(told) shouldBe told
        facts.lengthOf(null).shouldBeNull()
        facts.soundStart shouldBe Duration.ZERO
        facts.size shouldBe screen
    }

    test("a film in fragments has the length it names for all of them, or none") {
        val open = factsOf(Mp4File.of(Mp4File.header, pictures, Mp4File.box("mvex")))
        open.lengthOf(told).shouldBeNull()
        val heads = listOf(Mp4File.words(0, 12_000), Mp4File.words(WIDE) + Mp4File.longs(12_000L))
        heads.forEach { head ->
            val more = Mp4File.box("mvex", Mp4File.box("mehd", head))
            factsOf(Mp4File.of(Mp4File.header, more)).lengthOf(told) shouldBe 12.seconds
        }
        listOf(0, -1).forEach { length ->
            val more = Mp4File.box("mvex", Mp4File.box("mehd", Mp4File.words(0, length)))
            val facts = factsOf(Mp4File.of(Mp4File.header, more))
            facts.lengthOf(told).shouldBeNull()
        }
    }

    test("a sound begins after the empty edits of its track") {
        val short = Mp4File.track(kind = "soun", edits = late)
        val first = Mp4File.track(kind = "vide", edits = Mp4File.edits(9_000, -1, 1))
        factsOf(Mp4File.of(Mp4File.header, first, short)).soundStart shouldBe 1_500.milliseconds
        factsOf(Mp4File.of(Mp4File.header, first, short), MediaKind.QuickTime).soundStart shouldBe 1_500.milliseconds
        val empty = Mp4File.longs(2_000L, -1L) + Mp4File.words(1)
        val list = Mp4File.words(WIDE, 2) + empty + Mp4File.longs(1L, 0L) + Mp4File.words(1)
        val long = Mp4File.track(kind = "soun", edits = Mp4File.box("elst", list))
        val times = Mp4File.words(WIDE) + Mp4File.longs(0L, 0L)
        val clock = Mp4File.box("mvhd", times + Mp4File.words(Mp4File.SCALE))
        factsOf(Mp4File.of(clock, long)).soundStart shouldBe 2.seconds
        factsOf(Mp4File.of(first, short)).soundStart shouldBe Duration.ZERO
    }

    test("a box may name a long size or reach to the end of the file") {
        val inside = Mp4File.header + Mp4File.track(kind = "soun", edits = late)
        val movie = Mp4File.long("moov", inside.size + 16L, inside)
        val data = Mp4File.long("mdat", 24L, ByteArray(8))
        factsOf(data + movie).soundStart shouldBe 1_500.milliseconds
        val open = Mp4File.box("moov", inside)
        factsOf(ByteArray(WORD) + open.drop(WORD)).soundStart shouldBe 1_500.milliseconds
        factsOf(Mp4File.box("ftyp") + open.copyOf(open.size - 1)).soundStart shouldBe Duration.ZERO
    }

    test("the sound of a Matroska film begins with its first block") {
        val clusters = MatroskaFile.part(
            MatroskaFile.CLUSTER,
            MatroskaFile.number("E7", 1_000),
            MatroskaFile.block(track = PICTURES, shift = 0),
            MatroskaFile.part("A0", MatroskaFile.block(track = SOUND, shift = 700, id = "A1")),
        )
        val scale = MatroskaFile.part("1549A966", MatroskaFile.number("2AD7B1", 2_000_000))
        val facts = factsOf(MatroskaFile.of(tracks(), clusters), MediaKind.Matroska)
        facts.soundStart shouldBe 700.milliseconds
        facts.size shouldBe screen
        val slow = factsOf(MatroskaFile.of(scale, tracks(), clusters), MediaKind.Matroska)
        slow.soundStart shouldBe 1_400.milliseconds
        val delay = MatroskaFile.number("56AA", 100_000_000)
        val delayed = factsOf(MatroskaFile.of(tracks(delay), clusters), MediaKind.Matroska)
        delayed.soundStart shouldBe 600.milliseconds
        val live = MatroskaFile.endless(
            MatroskaFile.CLUSTER,
            MatroskaFile.number("E7", 0),
            MatroskaFile.block(track = PICTURES, shift = 0),
            MatroskaFile.endless(MatroskaFile.CLUSTER, MatroskaFile.number("E7", 800)),
            MatroskaFile.block(track = SOUND, shift = -100),
        )
        factsOf(MatroskaFile.of(tracks(), live), MediaKind.Matroska).soundStart shouldBe 700.milliseconds
    }

    test("a Matroska film without a sound has no start of it") {
        val silent = MatroskaFile.part("1654AE6B", MatroskaFile.track(PICTURES, PICTURES))
        val cluster = MatroskaFile.part(MatroskaFile.CLUSTER, MatroskaFile.block(track = SOUND, shift = 700))
        factsOf(MatroskaFile.of(silent, cluster), MediaKind.Matroska).soundStart shouldBe Duration.ZERO
        factsOf(MatroskaFile.of(tracks()), MediaKind.Matroska).soundStart shouldBe Duration.ZERO
        factsOf(ByteArray(PICTURES), MediaKind.Avi).size.shouldBeNull()
    }

    test("bytes that break the rules tell nothing and end") {
        val films = listOf(
            MediaKind.Mp4 to Mp4File.of(Mp4File.header, pictures, Mp4File.track(kind = "soun", edits = late)),
            MediaKind.Matroska to MatroskaFile.of(tracks(), MatroskaFile.block(track = SOUND, shift = 5)),
        )
        films.forEach { [kind, film] ->
            film.indices.forEach { index ->
                val changed = listOf(0, 1, Byte.MAX_VALUE.toInt(), -1).map { value ->
                    film.copyOf().apply { set(index = index, value = value.toByte()) }
                }
                (changed + film.copyOf(index + 1)).forEach { bytes ->
                    val facts = factsOf(bytes, kind)
                    facts.soundStart.isNegative() shouldBe false
                    facts.soundStart.isFinite() shouldBe true
                }
            }
        }
    }
})
