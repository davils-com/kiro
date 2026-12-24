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

package com.davils.kiro.platform.video.decode

import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.CheckedDecoder
import com.davils.kiro.platform.video.decode.internal.SystemFilm
import com.davils.kiro.platform.video.decode.internal.VideoException
import com.davils.kiro.platform.video.decode.internal.readable
import com.davils.kiro.platform.video.fixture.FakeSource
import com.davils.kiro.platform.video.fixture.FakeVideo
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration.Companion.seconds

class CheckedDecoderTest : FunSpec({
    test("a decoder is asked for places within the video and for sizes it does not have yet") {
        val source = FakeSource(ByteArray(1))
        val raw = FakeVideo(VideoSize(width = 3_840, height = 2_160))
        val done = Outcome.Success(Unit)
        val decoder = CheckedDecoder(raw = raw, reader = readable(source::open)).use { decoder ->
            decoder.info shouldBe raw.info
            decoder.read() shouldBe Outcome.Success(null)
            decoder.seek(9.seconds) shouldBe done
            decoder.fit(VideoSize(width = 1_920, height = 1_920)) shouldBe done
            decoder.fit(VideoSize(width = 192, height = 192)) shouldBe done
            shouldThrow<IllegalArgumentException> { decoder.seek((-1).seconds) }
            decoder
        }
        decoder.close()
        raw.calls shouldBe listOf("seek 3s", "fit 192x108", "close")
        source.closed shouldBe 1
        decoder.read().failureOrNull() shouldBe VideoFailure(VideoFailureReason.Closed)
    }

    test("no picture gets larger than the largest there is") {
        val huge = VideoSize(width = 16_000, height = 1_000)
        val raw = FakeVideo(huge)
        CheckedDecoder(raw = raw, reader = readable(FakeSource(ByteArray(1))::open)).use { decoder ->
            val sizes = listOf(huge, huge.copy(width = 960), huge)
            sizes.forEach { size -> decoder.fit(size) shouldBe Outcome.Success(Unit) }
        }
        raw.calls shouldBe listOf("fit 960x60", "fit 1920x120", "close")
    }

    test("what a decoder throws is a damaged video") {
        val raw = FakeVideo(size = VideoSize(width = 1, height = 1), isBroken = true)
        CheckedDecoder(raw = raw, reader = readable(FakeSource(ByteArray(1))::open)).use { decoder ->
            decoder.read().failureOrNull() shouldBe VideoFailure(VideoFailureReason.Damaged)
        }
    }

    test("the kind of file is known by its first bytes") {
        val heads = mapOf(
            "\u0000\u0000\u0000\u0018ftypisom" to VideoContainer.Mp4,
            "\u0000\u0000\u0000\u0018ftypqt  " to VideoContainer.QuickTime,
            "\u0000\u0000\u0000\u0018moov    " to VideoContainer.QuickTime,
            "\u001AEß£12345678" to VideoContainer.Matroska,
            "OggS12345678" to VideoContainer.Ogg,
            "RIFF1234AVI " to VideoContainer.Avi,
            "G@\u0000\u0010        " to VideoContainer.Other,
        )
        heads.forEach { [text, container] ->
            val bytes = ByteArray(text.length) { index -> text[index].code.toByte() }
            val film = SystemFilm.of(reader = readable(FakeSource(bytes)::open), head = ByteString(bytes))
            film.container shouldBe container
            film.size shouldBe bytes.size.toLong()
        }
        listOf("abc", "RIFF1234WAVE", "#EXTM3U\n#EXT").forEach { text ->
            val bytes = text.encodeToByteArray()
            val other = shouldThrow<VideoException> {
                SystemFilm.of(reader = readable(FakeSource(bytes)::open), head = ByteString(bytes))
            }
            other.failure.reason shouldBe VideoFailureReason.UnknownFormat
            other.copyForStackTraceRecovery().failure shouldBe other.failure
        }
    }
})
