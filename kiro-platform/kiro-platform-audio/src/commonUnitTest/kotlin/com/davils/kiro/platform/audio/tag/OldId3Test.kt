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
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.bytes
import com.davils.kiro.platform.audio.tag.internal.OldId3
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class OldId3Test : FunSpec({
    test("the tag at the end gives its texts") {
        val tags = read(ByteArray(SOUND) + oldTag(trackMark = 0))
        tags[AudioTag.Title] shouldBe "Title"
        tags[AudioTag.Artist] shouldBe "Artist"
        tags[AudioTag.Album] shouldBe "Album"
        tags[AudioTag.Date] shouldBe "1999"
        tags[AudioTag.Comment] shouldBe "Comment"
        tags[AudioTag.Track] shouldBe "2"
    }

    test("the track needs its mark") {
        read(oldTag(trackMark = 1))[AudioTag.Track] shouldBe null
    }

    test("a file without the tag has no texts") {
        read(ByteArray(SOUND)) shouldBe AudioTags.None
        read(ByteArray(1)) shouldBe AudioTags.None
    }
}) {
    private companion object {
        const val SOUND: Int = 500

        fun oldTag(trackMark: Int): ByteArray {
            val texts = listOf("Title" to 30, "Artist" to 30, "Album" to 30, "1999" to 4, "Comment" to 28)
            return bytes {
                latin("TAG")
                texts.forEach { [text, size] -> latin(text.padEnd(length = size, padChar = '\u0000')) }
                of(trackMark, 2, 0)
            }
        }

        suspend fun read(file: ByteArray): AudioTags {
            val source = Waves.sourceOf(file)
            return source.open().use { reader -> OldId3.of(ByteFeed(reader)) }
        }
    }
}
