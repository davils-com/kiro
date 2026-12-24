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

import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.tag.internal.PictureBlock
import com.davils.kiro.platform.audio.tag.internal.VorbisTexts
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString
import kotlin.io.encoding.Base64

class VorbisTextsTest : FunSpec({
    test("the lines give the texts, and the first of a name wins") {
        val tags = VorbisTexts.of(TagBytes.comments("title=Ä", "TITLE=B", "TrackNumber=4", "nothing", "OTHER=x"))
        tags[AudioTag.Title] shouldBe "Ä"
        tags[AudioTag.Track] shouldBe "4"
        tags.texts.size shouldBe 2
    }

    test("the cover is unpacked") {
        val picture = TagBytes.picture(type = PNG, data = byteArrayOf(1, 2))
        val tags = VorbisTexts.of(TagBytes.comments("METADATA_BLOCK_PICTURE=${Base64.encode(picture)}"))
        tags.cover shouldBe AudioCover(type = PNG, bytes = ByteString(1, 2))
    }

    test("a cover that is none is left out") {
        VorbisTexts.of(TagBytes.comments("METADATA_BLOCK_PICTURE=***")).cover.shouldBeNull()
        val whole = TagBytes.picture(type = PNG, data = byteArrayOf(1, 2))
        val sizes = listOf(2, 6, 20, 40, whole.size - 1)
        sizes.forEach { size -> PictureBlock.of(whole.copyOf(size)).shouldBeNull() }
    }

    test("a list that ends too early gives what it has") {
        val whole = TagBytes.comments("TITLE=A", "ARTIST=B")
        VorbisTexts.of(whole.copyOf(whole.size - "ARTIST=B".length))[AudioTag.Title] shouldBe "A"
        VorbisTexts.of(ByteArray(2)) shouldBe AudioTags.None
        VorbisTexts.of(byteArrayOf(-1, -1, -1, -1)) shouldBe AudioTags.None
    }
}) {
    private companion object {
        const val PNG: String = "image/png"
    }
}
