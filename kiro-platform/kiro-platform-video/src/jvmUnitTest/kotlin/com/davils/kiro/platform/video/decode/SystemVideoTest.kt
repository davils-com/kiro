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
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.fixture.BrokenReader
import com.davils.kiro.platform.video.fixture.Films
import com.davils.kiro.platform.video.fixture.Lure
import com.davils.kiro.platform.video.fixture.isCodecTest
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeOneOf
import io.kotest.matchers.collections.shouldBeSorted
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val FRAMES: Int = 60
private const val RATE: Double = 30.0
private const val SLACK: Double = 0.03
private const val HEAD: Int = 64
private const val HALVES: Double = 4.0

private val PIECES: Duration = 6.seconds

class SystemVideoTest : FunSpec({
    val quarters = listOf("red", "green", "blue", "white")
    val step = 40.milliseconds
    val done = Outcome.Success(Unit)

    test("the system decodes every picture of a film in its colors").config(enabled = isCodecTest) {
        Films.open(Films.FILM).use { decoder ->
            val info = decoder.info
            info.size shouldBe VideoSize(width = 320, height = 180)
            info.container shouldBe VideoContainer.Mp4
            info.codec shouldBe VideoCodec.H264
            info.frameRate.shouldNotBeNull() shouldBe (RATE plusOrMinus 1.0)
            Films.distance(time = info.length, other = 2.seconds) shouldBeLessThan step * 2
            val frames = Films.rest(decoder)
            frames.size shouldBe FRAMES
            val times = frames.map { frame -> frame.time }
            times.shouldBeSorted()
            times.first() shouldBe Duration.ZERO
            frames.map(Films::colorsOf).distinct() shouldBe listOf(quarters)
            Films.shareOf(frames[FRAMES / 2]) shouldBe (1.0 / 2 plusOrMinus SLACK)
        }
    }

    test("the system goes to a picture and shows it again").config(enabled = isCodecTest) {
        Films.open(Films.FILM).use { decoder ->
            listOf(2 + 1, 1, 0).forEach { half ->
                val place = 500.milliseconds * half
                decoder.seek(place) shouldBe done
                val frame = Films.next(decoder).shouldNotBeNull()
                Films.distance(time = frame.time, other = place) shouldBeLessThan step
                Films.shareOf(frame) shouldBe (half / HALVES plusOrMinus SLACK)
            }
            decoder.seek(9.seconds) shouldBe done
            Films.rest(decoder).size shouldBeLessThan 2
        }
    }

    test("the pictures become as small as they are shown, in the middle of the film").config(enabled = isCodecTest) {
        Films.open(Films.FILM).use { decoder ->
            val first = Films.next(decoder).shouldNotBeNull()
            decoder.fit(VideoSize(width = 160, height = 400)) shouldBe done
            val rest = Films.rest(decoder)
            rest.last().size shouldBe VideoSize(width = 160, height = 90)
            Films.distance(time = rest.first().time, other = first.time) shouldBeLessThan step
            Films.colorsOf(rest.last()) shouldBe quarters
            rest.size + 1 shouldBe FRAMES
        }
    }

    test("a film that lies on its side is shown upright").config(enabled = isCodecTest) {
        Films.open(Films.TURNED).use { decoder ->
            decoder.info.size shouldBe VideoSize(width = 180, height = 320)
            val frame = Films.next(decoder).shouldNotBeNull()
            frame.size shouldBe decoder.info.size
            Films.colorsOf(frame) shouldBe listOf("blue", "red", "white", "green")
        }
    }

    test("a film larger than any player shows is small from its first picture on").config(enabled = isCodecTest) {
        Films.open(Films.LARGE).use { decoder ->
            decoder.info.size shouldBe VideoSize(width = 3_840, height = 2_160)
            Films.next(decoder).shouldNotBeNull().size shouldBe VideoSize(width = 1_920, height = 1_080)
            decoder.fit(VideoSize(width = 320, height = 320)) shouldBe done
            decoder.seek(Duration.ZERO) shouldBe done
            val frames = Films.rest(decoder)
            frames.last().size shouldBe VideoSize(width = 320, height = 180)
            Films.colorsOf(frames.last()).distinct() shouldBe listOf("red")
        }
    }

    test("a film in fragments goes on to its last picture").config(enabled = isCodecTest) {
        val source = Films.sourceOf(Films.PIECES)
        Films.open(source).use { decoder ->
            Films.distance(time = decoder.info.length ?: PIECES, other = PIECES) shouldBeLessThan step * 2
            decoder.seek(PIECES - 1.seconds) shouldBe done
            val times = Films.rest(decoder).map { frame -> frame.time }
            Films.distance(time = times.first(), other = PIECES - 1.seconds) shouldBeLessThan step * 2
            Films.distance(time = times.last(), other = PIECES) shouldBeLessThan step * 2
        }
        val end = VideoDecoders().still(source = source, position = PIECES * 2)
        Films.distance(time = end.getOrNull()?.time, other = PIECES) shouldBeLessThan step * 2
    }

    test("a still picture is taken out of the middle").config(enabled = isCodecTest) {
        val decoders = VideoDecoders()
        val bounds = VideoSize(width = 80, height = 80)
        val still = decoders.still(source = Films.sourceOf(Films.FILM), position = 1.seconds, bounds = bounds)
        val frame = still.getOrNull().shouldNotBeNull()
        frame.size shouldBe VideoSize(width = 80, height = 45)
        Films.colorsOf(frame) shouldBe quarters
    }

    test("a source that breaks while the system reads is unreadable, not damaged").config(enabled = isCodecTest) {
        BrokenReader(bytes = Films.bytesOf(Films.FILM), place = Limits.HEAD).use { reader ->
            val opened = VideoDecoders().open(source = { reader })
            opened.failureOrNull()?.reason shouldBe VideoFailureReason.Unreadable
        }
    }

    test("a film that is cut off is refused, whatever the system can decode") {
        val film = Films.bytesOf(Films.FILM).copyOf(newSize = 1_000)
        val opened = VideoDecoders().open(mediaSourceOf(ByteString(film)))
        val failure = opened.failureOrNull()
        val expected = listOf(VideoFailureReason.Unsupported, VideoFailureReason.Damaged, VideoFailureReason.NoCodecs)
        failure.shouldNotBeNull().reason shouldBeOneOf expected
    }

    test("a film that names addresses loads nothing").config(enabled = isCodecTest) {
        Lure().use { lure ->
            val decoders = VideoDecoders()
            lure.lists.forEach { list ->
                decoders.open(list).failureOrNull()?.reason shouldBe VideoFailureReason.UnknownFormat
            }
            listOf(lure.film(Films.FILM), lure.pointer()).forEach { film ->
                val still = decoders.still(source = film, position = 1.seconds)
                still.failureOrNull().shouldNotBeNull()
            }
            lure.visits shouldBe 0
        }
    }

    test("a file that is no video is refused").config(enabled = isCodecTest) {
        val film = Films.bytesOf(Films.FILM)
        val text = "Hello, this is a text"
        val files = listOf(
            film.copyOf(newSize = 1_000),
            ByteArray(film.size) { index -> film[index].takeIf { index < HEAD } ?: 0 },
        )
        val decoders = VideoDecoders()
        val none = decoders.open(mediaSourceOf(ByteString(text.encodeToByteArray())))
        none.failureOrNull()?.reason shouldBe VideoFailureReason.UnknownFormat
        files.forEach { bytes ->
            val failure = decoders.open(mediaSourceOf(ByteString(bytes))).failureOrNull()
            val expected = listOf(VideoFailureReason.Unsupported, VideoFailureReason.Damaged)
            failure.shouldNotBeNull().reason shouldBeOneOf expected
        }
    }
})
