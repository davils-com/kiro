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

import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.fixture.FakeFilm
import com.davils.kiro.platform.video.fixture.FakeSource
import com.davils.kiro.platform.video.fixture.LateFit
import com.davils.kiro.platform.video.fixture.OtherFilm
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val MANY: Int = 1_000

@Suppress("MissingUseCall")
class VideoDecodersTest : FunSpec({
    test("the decoder of the application comes first and sees the head of the file") {
        val film = FakeFilm()
        val seen = mutableListOf<ByteString>()
        val passing = VideoDecoderFactory { _, head ->
            seen += head
            null
        }
        val source = FakeSource(ByteArray(100) { index -> index.toByte() })
        val decoders = VideoDecoders(factories = listOf(passing, film))
        decoders.open(source).getOrNull() shouldBe film.decoders.single()
        seen.first() shouldBe ByteString(ByteArray(Limits.HEAD) { index -> index.toByte() })
        source.closed shouldBe 1
        decoders.isAdded(source = source, head = ByteString()) shouldBe true
        film.decoders.last().isClosed shouldBe true
        VideoDecoders(listOf(passing)).isAdded(source = source, head = ByteString()) shouldBe false
    }

    test("a source nobody decodes and one that does not answer are failures") {
        val decoders = VideoDecoders(isAskingSystem = false)
        val reasons = listOf(FakeSource(ByteArray(9)), FakeSource(content = ByteArray(99), limit = 0)).map { source ->
            val failure = decoders.open(source).failureOrNull()
            source.closed shouldBe 1
            failure?.reason
        }
        reasons shouldBe listOf(VideoFailureReason.Unsupported, VideoFailureReason.Unreadable)
        val broken = VideoDecoders(listOf(VideoDecoderFactory { _, _ -> error("Broken") }))
        val failure = broken.open(mediaSourceOf(ByteString(1, 2))).failureOrNull()
        failure shouldBe VideoFailure(VideoFailureReason.Damaged)
    }

    listOf(Duration.ZERO, 1.seconds).forEach { place ->
        test("a still picture at $place keeps its bounds, although the decoder needs a moment for them") {
            val film = OtherFilm { decoder -> LateFit(decoder) }
            val bounds = VideoSize(width = 16, height = 8)
            val decoders = VideoDecoders(listOf(film))
            val still = decoders.still(source = FakeSource(ByteArray(9)), position = place, bounds = bounds)
            val frame = still.getOrNull().shouldNotBeNull()
            frame.size shouldBe bounds
            frame.time shouldBe place
            val frames = film.decoders.single().frames
            frames.count { left -> left.read { left } != null } shouldBe 1
        }
    }

    test("a still picture is taken from the place asked for") {
        val film = FakeFilm()
        val decoders = VideoDecoders(listOf(film))
        val source = FakeSource(ByteArray(9))
        val picture = decoders.still(source = source, position = 1.seconds, bounds = VideoSize(width = 8, height = 8))
        val frame = picture.getOrNull().shouldNotBeNull()
        frame.time shouldBe 1.seconds
        frame.size shouldBe VideoSize(width = 8, height = 4)
        film.decoders.single().isClosed shouldBe true
        val first = decoders.still(source).getOrNull()
        first?.time shouldBe 0.milliseconds
        listOf(film.length, film.length * 2, film.length * MANY).forEach { place ->
            val last = decoders.still(source = source, position = place).getOrNull()
            last?.time shouldBe film.length - FakeFilm.STEP
        }
        shouldThrow<IllegalArgumentException> { decoders.still(source = source, position = (-1).seconds) }
        val empty = VideoDecoders(listOf(FakeFilm(length = 0.seconds)))
        empty.still(source).failureOrNull() shouldBe VideoFailure(VideoFailureReason.Damaged)
    }
})
