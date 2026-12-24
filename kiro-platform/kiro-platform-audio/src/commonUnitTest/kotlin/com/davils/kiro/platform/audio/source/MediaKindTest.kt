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

package com.davils.kiro.platform.audio.source

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

class MediaKindTest : FunSpec({
    test("a file is known by its first bytes") {
        val heads = mapOf(
            "\u0000\u0000\u0000\u0018ftypqt  " to MediaKind.QuickTime,
            "\u0000\u0000\u0000\u0008wide\u0000\u0000\u0000\u0000" to MediaKind.QuickTime,
            "\u0000\u0000\u0000\u0018ftypisom" to MediaKind.Mp4,
            "\u001AEß£12345678" to MediaKind.Matroska,
            "OggS\u0000\u0002      " to MediaKind.Ogg,
            "RIFF1234AVI " to MediaKind.Avi,
            "0&²u\u008EfÏ\u0011¦Ù\u0000ª" to MediaKind.WindowsMedia,
            "FLV\u0001\u0005\u0000\u0000\u0000\t   " to MediaKind.Flash,
            "\u0000\u0000\u0001ºD       " to MediaKind.ProgramStream,
            "G@\u0000\u0010        " to MediaKind.TransportStream,
            "RIFF1234WAVE" to MediaKind.Wave,
            "FORM1234AIFC" to MediaKind.Aiff,
            "fLaC\u0000\u0000\u0000\"    " to MediaKind.Flac,
            "ÿñP\u0080        " to MediaKind.Adts,
            "\u000Bw          " to MediaKind.Ac3,
            "caff\u0000\u0001      " to MediaKind.CoreAudio,
            ".snd        " to MediaKind.Sun,
            "#!AMR\n      " to MediaKind.Amr,
            "#!AMR-WB\n   " to MediaKind.WideAmr,
        )
        heads.forEach { [text, kind] -> kindOf(text) shouldBe kind }
        heads.values.toSet() shouldBe MediaKind.entries.toSet()
    }

    test("a text, a list of addresses and a file that is too short are none of them") {
        val others = listOf(
            "#EXTM3U\n#EXT-X-VERSION:3",
            "<?xml version=\"1.0\"?><MPD>",
            "v=0\r\no=- 0 0 IN IP4 127.0.0.1",
            "[playlist]\nFile1=http://127.0.0.1",
            "RIFF1234WEBP",
            "ID3\u0004\u0000\u0000\u0000\u0000\u0000\u0000#EXTM3U",
            "OggS",
            "",
        )
        others.forEach { text -> kindOf(text).shouldBeNull() }
    }
}) {
    private companion object {
        fun kindOf(text: String): MediaKind? =
            MediaKind.of(ByteString(ByteArray(text.length) { index -> text[index].code.toByte() }))
    }
}
