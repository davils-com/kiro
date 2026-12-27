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

import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.fixture.Bytes
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.tag.internal.Id3Reader
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

class Id3Test : FunSpec({
    test("a tag of the last version gives its texts") {
        val names = mapOf(
            "TIT2" to AudioTag.Title,
            "TPE1" to AudioTag.Artist,
            "TALB" to AudioTag.Album,
            "TPE2" to AudioTag.AlbumArtist,
            "TCOM" to AudioTag.Composer,
            "TCON" to AudioTag.Genre,
            "TDRC" to AudioTag.Date,
            "TRCK" to AudioTag.Track,
            "TPOS" to AudioTag.Disc,
        )
        val body = names.keys.fold(ByteArray(0)) { all, name -> all + TagBytes.frame(name, TagBytes.text("$name ä")) }
        val tags = tagsOf(version = 4, body = body)
        names.forEach { [name, tag] -> tags?.get(tag) shouldBe "$name ä" }
        tags?.get(AudioTag.Comment).shouldBeNull()
    }

    test("a tag of the second version has short names") {
        val picture = bytes {
            of(0)
            latin("PNG")
            of(1, 0, 2, 1)
        }
        val body = TagBytes.shortFrame("TT2", TagBytes.text("A")) +
            TagBytes.shortFrame("PIC", picture) +
            TagBytes.shortFrame("COM", described(language = "eng", name = "", text = "Fine"))
        val tags = tagsOf(version = 2, body = body)
        tags?.get(AudioTag.Title) shouldBe "A"
        tags?.get(AudioTag.Comment) shouldBe "Fine"
        tags?.cover shouldBe AudioCover(type = "image/png", bytes = ByteString(2, 1))
    }

    test("wide texts are read in both byte orders, and Latin texts as such") {
        val little = byteArrayOf(1, -1, -2, 0xE9.toByte(), 0, 'x'.code.toByte(), 0, 0, 0)
        val big = byteArrayOf(1, -2, -1, 0, 0xE9.toByte())
        val bare = byteArrayOf(2, 0x04, 0x36)
        val latin = byteArrayOf(0, 0xE9.toByte())
        val body = TagBytes.frame(TITLE, little) +
            TagBytes.frame("TPE1", big) +
            TagBytes.frame("TALB", bare) +
            TagBytes.frame("TCOM", latin)
        val tags = tagsOf(version = 3, body = body)
        tags?.get(AudioTag.Title) shouldBe "éx"
        tags?.get(AudioTag.Artist) shouldBe "é"
        tags?.get(AudioTag.Album) shouldBe "ж"
        tags?.get(AudioTag.Composer) shouldBe "é"
    }

    test("a cover is taken with its type, and the first one wins") {
        val body = TagBytes.frame(PICTURE, pictureOf(type = "image/jpeg", name = "Front", 1, 2)) +
            TagBytes.frame(PICTURE, pictureOf(type = "image/png", name = "", 0))
        val cover = AudioCover(type = "image/jpeg", bytes = ByteString(1, 2))
        tagsOf(version = 3, body = body)?.cover shouldBe cover
    }

    test("the loudness is read from the named texts") {
        val names = mapOf(
            "replaygain_track_gain" to "-6.50 dB",
            "REPLAYGAIN_TRACK_PEAK" to "0.9",
            "REPLAYGAIN_ALBUM_GAIN" to "+1.5 dB",
            "REPLAYGAIN_ALBUM_PEAK" to "loud",
        )
        val body = names.entries.fold(ByteArray(0)) { all, [name, value] ->
            all + TagBytes.frame("TXXX", described(language = "", name = name, text = value))
        }
        tagsOf(version = 3, body = body)?.gain shouldBe ReplayGain(track = -6.5f, album = 1.5f, trackPeak = 0.9f)
    }

    test("a comment with a description is not the comment") {
        val body = TagBytes.frame("COMM", described(language = "eng", name = "about", text = "No")) +
            TagBytes.frame("COMM", described(language = "eng", name = "", text = "Yes"))
        tagsOf(version = 3, body = body)?.get(AudioTag.Comment) shouldBe "Yes"
    }

    test("masked bytes are restored, for the whole tag and for a single frame") {
        val masked = byteArrayOf(0, -1, 0, 0xE0.toByte())
        val single = TagBytes.frame(name = TITLE, body = byteArrayOf(0, 0, 0, 3) + masked, flags = 0x03)
        val short = bytes {
            latin(TITLE)
            big(value = masked.size - 1L, size = Bytes.WORD)
            of(0, 0)
            add(masked)
        }
        tagsOf(version = 3, body = short, flags = 0x80)?.get(AudioTag.Title) shouldBe "ÿà"
        tagsOf(version = 4, body = single)?.get(AudioTag.Title) shouldBe "ÿà"
    }

    test("an extended head is passed over") {
        val frame = TagBytes.frame(TITLE, TagBytes.text("A"))
        val old = byteArrayOf(0, 0, 0, 6) + ByteArray(6) + frame
        val new = byteArrayOf(0, 0, 0, 6) + ByteArray(2) + frame
        tagsOf(version = 3, body = old, flags = EXTENDED)?.get(AudioTag.Title) shouldBe "A"
        tagsOf(version = 4, body = new, flags = EXTENDED)?.get(AudioTag.Title) shouldBe "A"
        tagsOf(version = 4, body = ByteArray(2), flags = EXTENDED) shouldBe AudioTags.None
    }

    test("a packed frame, an empty one and one that is too long are left out") {
        val packed = TagBytes.frame(name = TITLE, body = TagBytes.text("A"), flags = 0x08)
        val long = "TALB".encodeToByteArray() + byteArrayOf(0, 0, 1, 0, 0, 0)
        val body = packed + TagBytes.frame("TPE1", ByteArray(0)) + TagBytes.frame("PIC", ByteArray(2)) + long
        tagsOf(version = 4, body = body) shouldBe AudioTags.None
    }

    context("a frame that is longer than its tag ends the tag, whatever size it names") {
        val sizes = listOf(0x7FFFFF00L, 0x7FFFFFF0L, 0x7FFFFFF6L, 0x7FFFFFFFL, 0x80000000L, 0xFFFFFFFFL)
        withTests(sizes) { size ->
            val long = TagBytes.headOf(name = "TPE1", size = size)
            val title = TagBytes.frame(TITLE, TagBytes.text("A"))
            tagsOf(version = 3, body = long) shouldBe AudioTags.None
            tagsOf(version = 3, body = title + long)?.texts shouldBe mapOf(AudioTag.Title to "A")
        }
    }

    test("a text is cut where nobody would read on") {
        val letters = ByteArray(4 * Limits.TEXT) { 'A'.code.toByte() }
        val body = TagBytes.frame(TITLE, byteArrayOf(1, -1, -2) + letters) +
            TagBytes.frame("TPE1", byteArrayOf(0) + letters) +
            TagBytes.frame("TALB", byteArrayOf(3) + letters)
        val tags = tagsOf(version = 3, body = body)
        tags?.get(AudioTag.Title)?.length shouldBe Limits.TEXT - 1
        tags?.get(AudioTag.Artist)?.length shouldBe Limits.TEXT
        tags?.get(AudioTag.Album)?.length shouldBe Limits.TEXT
    }

    test("a damaged picture is no cover") {
        val unended = TagBytes.frame(PICTURE, byteArrayOf(0) + "image".repeat(100).encodeToByteArray() + ByteArray(9))
        tagsOf(version = 3, body = unended)?.cover.shouldBeNull()
        tagsOf(version = 2, body = TagBytes.shortFrame("PIC", ByteArray(2)))?.cover.shouldBeNull()
    }

    test("what is no tag, or one of an unknown version, gives nothing") {
        Id3Reader.of(ByteArray(2)).shouldBeNull()
        Id3Reader.of(ByteArray(Id3Reader.HEAD * 2)).shouldBeNull()
        tagsOf(version = 9, body = ByteArray(Id3Reader.HEAD)).shouldBeNull()
        val body = ByteArray(200)
        val sized = Id3Reader.sizeOf(TagBytes.tag(version = 4, body = body, flags = 0x10))
        sized shouldBe body.size + 2 * Id3Reader.HEAD
    }
}) {
    private companion object {
        const val TITLE: String = "TIT2"
        const val PICTURE: String = "APIC"
        const val EXTENDED: Int = 0x40

        fun tagsOf(version: Int, body: ByteArray, flags: Int = 0): AudioTags? =
            Id3Reader.of(TagBytes.tag(version = version, body = body, flags = flags))

        fun described(language: String, name: String, text: String): ByteArray = bytes {
            of(0)
            latin(language + name)
            of(0)
            latin(text)
        }

        fun pictureOf(type: String, name: String, vararg data: Int): ByteArray = bytes {
            of(0)
            latin(type)
            of(0, 1)
            latin(name)
            of(0)
            of(*data)
        }
    }
}
