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

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.tag.internal.Mp4Facts
import com.davils.kiro.platform.audio.tag.internal.Mp4Tags
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

class Mp4TagsTest : FunSpec({
    test("the texts, numbers and the cover are read") {
        val items = text(name = TITLE, value = "Title") +
            text(name = "\u00A9ART", value = "Artist") +
            item(name = TRACK, kind = 0, data = byteArrayOf(0, 0, 0, 3, 0, 9, 0, 0)) +
            item(name = DISC, kind = 0, data = byteArrayOf(0, 0, 0, 1, 0, 0)) +
            item(name = COVER, kind = 14, data = byteArrayOf(1, 2)) +
            free(name = "replaygain_track_gain", value = "-3.0 dB")
        val tags = read(movie(items)).tags
        tags[AudioTag.Title] shouldBe "Title"
        tags[AudioTag.Artist] shouldBe "Artist"
        tags[AudioTag.Track] shouldBe "3/9"
        tags[AudioTag.Disc] shouldBe "1"
        tags.cover shouldBe AudioCover(type = "image/png", bytes = ByteString(1, 2))
        tags.gain shouldBe ReplayGain(track = -3f)
    }

    test("empty numbers and items without a value are left out") {
        val items = item(name = TRACK, kind = 0, data = ByteArray(2)) +
            item(name = DISC, kind = 0, data = ByteArray(2 * Bytes.WORD)) +
            Bytes.box(TITLE, ByteArray(0)) +
            Bytes.box(FREE, Bytes.box(DATA, ByteArray(2 * Bytes.WORD))) +
            item(name = COVER, kind = 13, data = byteArrayOf(1))
        val tags = read(movie(items)).tags
        tags.texts shouldBe emptyMap()
        tags.cover?.type shouldBe "image/jpeg"
    }

    test("the codec is the one of the first sound") {
        read(movie(ByteArray(0), track("avc1"), track("mp4a"))).codec shouldBe AudioCodec.Aac
        read(movie(ByteArray(0), track("alac"))).codec shouldBe AudioCodec.Alac
        read(movie(ByteArray(0), track("none"))).codec shouldBe null
        read(movie(ByteArray(0), Bytes.box("trak", ByteArray(0)))).codec shouldBe null
        read(Bytes.box(MOVIE, tabled(ByteArray(Bytes.WORD)))).codec shouldBe null
    }

    test("a box with a long size is passed over") {
        val long = bytes {
            big(value = 1L, size = Bytes.WORD)
            latin(SOUND)
            big(value = 20L, size = Long.SIZE_BYTES)
            skip(Bytes.WORD)
        }
        read(long + movie(text(name = TITLE, value = "A"))).tags[AudioTag.Title] shouldBe "A"
    }

    test("a file without a description, or with a broken box, has no texts") {
        val short = bytes {
            big(value = 2L, size = Bytes.WORD)
            latin(MOVIE)
            skip(MORE)
        }
        val inner = bytes {
            big(value = 3L, size = Bytes.WORD)
            skip(MORE)
        }
        val broken = listOf(
            Bytes.box(SOUND, ByteArray(MORE)),
            short,
            Bytes.box(MOVIE, inner),
            Bytes.box(MOVIE, ByteArray(MORE)),
        )
        broken.map { file -> read(file) }.forEach { facts ->
            facts.tags shouldBe AudioTags.None
            facts.codec shouldBe null
            facts.cut shouldBe null
        }
    }
}) {
    private companion object {
        const val TITLE: String = "\u00A9nam"
        const val TRACK: String = "trkn"
        const val DISC: String = "disk"
        const val COVER: String = "covr"
        const val FREE: String = "----"
        const val DATA: String = "data"
        const val MOVIE: String = "moov"
        const val SOUND: String = "mdat"
        const val MORE: Int = 20

        fun item(name: String, kind: Long, data: ByteArray): ByteArray {
            val content = bytes {
                big(value = kind, size = Bytes.WORD)
                skip(Bytes.WORD)
                add(data)
            }
            return Bytes.box(name, Bytes.box(DATA, content))
        }

        fun text(name: String, value: String): ByteArray = item(name = name, kind = 1, data = value.encodeToByteArray())

        fun free(name: String, value: String): ByteArray {
            val head = Bytes.box("name", ByteArray(Bytes.WORD) + name.encodeToByteArray())
            return Bytes.box(FREE, head + Bytes.box(DATA, ByteArray(2 * Bytes.WORD) + value.encodeToByteArray()))
        }

        fun track(codec: String): ByteArray = tabled(ByteArray(2 * Bytes.WORD) + Bytes.box(codec, ByteArray(MORE)))

        fun tabled(content: ByteArray): ByteArray {
            val table = Bytes.box("stsd", content)
            return Bytes.box("trak", Bytes.box("mdia", Bytes.box("minf", Bytes.box("stbl", table))))
        }

        fun movie(items: ByteArray, vararg tracks: ByteArray): ByteArray {
            val meta = Bytes.box("meta", ByteArray(Bytes.WORD) + Bytes.box("ilst", items))
            return Bytes.box(MOVIE, tracks.fold(ByteArray(0)) { all, track -> all + track } + Bytes.box("udta", meta))
        }

        suspend fun read(file: ByteArray): Mp4Facts {
            val source = Waves.sourceOf(file)
            return source.open().use { reader -> Mp4Tags.of(ByteFeed(reader)) }
        }
    }
}
