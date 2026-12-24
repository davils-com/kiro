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

package com.davils.kiro.platform.audio.play

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.fixture.FakeOutput
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.source.mediaSourceOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import kotlinx.io.bytestring.ByteString
import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class AudioPlayerTest : FunSpec({
    test("the player settles once everything asked for before is done") {
        playing { player, _ ->
            player.load(listOf(item("a")))
            player.settle()
            player.now.item?.id shouldBe "a"
        }
    }

    test("a sound is played to its end") {
        playing { player, output ->
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(500.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
            player.now.position.near(500.milliseconds)
            delay(1.seconds)
            player.now.status shouldBe PlayerStatus.Ended
            player.now.position shouldBe 1.seconds
            output.line.samples.size shouldBe SECOND * 2
            output.line.samples.matches(Waves.sine(SECOND))
        }
    }

    test("two sounds follow each other without a gap") {
        playing { player, output ->
            player.load(listOf(item(id = "a", frames = 3_333), item(id = "b", frames = 4_667, start = 3_333)))
            player.play()
            delay(600.milliseconds)
            player.now.item?.id shouldBe "b"
            player.now.position.near(600.milliseconds - 416.milliseconds)
            delay(1.seconds)
            output.lines shouldHaveSize 1
            output.line.samples.matches(Waves.sine(SECOND))
        }
    }

    test("the player holds at once and goes on where it was") {
        playing { player, output ->
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(300.milliseconds)
            player.pause()
            delay(1.seconds)
            player.now.status shouldBe PlayerStatus.Paused
            player.now.position.near(300.milliseconds)
            player.play()
            delay(1.seconds)
            player.now.status shouldBe PlayerStatus.Ended
            output.line.samples.matches(Waves.sine(SECOND))
        }
    }

    test("the player goes to an exact place") {
        playing { player, output ->
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(100.milliseconds)
            player.seek(500.milliseconds)
            delay(100.milliseconds)
            player.now.position.near(600.milliseconds)
            output.line.samples.matches(Waves.sine(frames = SECOND / 2, start = SECOND / 2), from = 1_000)
        }
    }

    test("a place behind the end is the end") {
        playing { player, _ ->
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(100.milliseconds)
            player.seek(60.seconds)
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Ended
        }
    }

    test("the queue is walked through and ends at its edges") {
        playing { player, _ ->
            player.load(listOf(item("a"), item("b"), item("c")))
            player.previous()
            delay(10.milliseconds)
            player.now.item?.id shouldBe "a"
            player.next()
            player.next()
            player.next()
            delay(10.milliseconds)
            player.now.item?.id shouldBe "c"
            player.select(1)
            player.select(-1)
            delay(10.milliseconds)
            player.now.item?.id shouldBe "b"
            player.now.status shouldBe PlayerStatus.Paused
        }
    }

    test("a repeated queue starts over, and a repeated sound stays") {
        playing { player, _ ->
            player.load(listOf(item(id = "a", frames = 2_000), item(id = "b", frames = 2_000)))
            player.repeat(Repetition.All)
            player.play()
            delay(600.milliseconds)
            player.now.item?.id shouldBe "a"
            player.previous()
            delay(50.milliseconds)
            player.now.item?.id shouldBe "b"
            player.repeat(Repetition.One)
            delay(1.seconds)
            player.now.item?.id shouldBe "b"
            player.now.status shouldBe PlayerStatus.Playing
            player.repeat(Repetition.Off)
            delay(1.seconds)
            player.now.status shouldBe PlayerStatus.Ended
        }
    }

    test("a queue is arranged anew around the sound that is heard") {
        playing { player, output ->
            val first = item(id = "a", frames = SECOND / 2)
            player.load(listOf(first, item("x")))
            player.play()
            delay(100.milliseconds)
            player.arrange(listOf(item("y"), first, item(id = "b", frames = SECOND / 2, start = SECOND / 2)))
            delay(500.milliseconds)
            player.now.item?.id shouldBe "b"
            delay(1.seconds)
            output.lines shouldHaveSize 1
            output.line.samples.matches(Waves.sine(SECOND))
            player.arrange(listOf(item("z")))
            delay(10.milliseconds)
            player.now.item?.id shouldBe "z"
        }
    }

    test("a broken sound stops the player, which can go on with the next") {
        playing { player, _ ->
            val broken = PlayerItem(id = "broken", source = mediaSourceOf(ByteString(ByteArray(100))))
            player.load(listOf(broken, item("b")))
            player.play()
            delay(10.milliseconds)
            player.now.status shouldBe PlayerStatus.Failed
            player.now.failure?.reason shouldBe AudioFailureReason.UnknownFormat
            player.next()
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
            player.now.item?.id shouldBe "b"
        }
    }

    test("a device that is taken away is replaced, and the sound goes on") {
        playing { player, output ->
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(300.milliseconds)
            output.line.isLost = true
            delay(400.milliseconds)
            output.lines shouldHaveSize 2
            output.lines.first().isClosed shouldBe true
            player.now.status shouldBe PlayerStatus.Playing
        }
    }

    test("a device that stands still before the end does not keep the queue open for good") {
        playing { player, output ->
            player.load(listOf(item("a")))
            player.play()
            delay(900.milliseconds)
            output.line.pause()
            delay(2.seconds)
            player.now.status shouldBe PlayerStatus.Playing
            delay(4.seconds)
            player.now.status shouldBe PlayerStatus.Ended
        }
    }

    test("without a device nothing is heard, until there is one") {
        playing { player, output ->
            output.isMissing = true
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Failed
            player.now.failure?.reason shouldBe AudioFailureReason.NoDevice
            output.isMissing = false
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
        }
    }

    test("another device goes on at the same place") {
        playing { player, output ->
            val device = AudioDevice(id = "b", name = "B")
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(300.milliseconds)
            player.use(device)
            delay(100.milliseconds)
            output.line.device shouldBe device
            player.now.position.near(400.milliseconds)
        }
    }

    test("a fast player takes half the time and keeps the pitch") {
        playing { player, output ->
            player.adjust(SoundSettings(speed = 2f))
            player.load(listOf(item(id = "a", frames = SECOND * 2)))
            player.play()
            delay(500.milliseconds)
            player.now.position.near(other = 1.seconds, reach = 80)
            delay(700.milliseconds)
            player.now.status shouldBe PlayerStatus.Ended
            val waves = 388..412
            crossings(output.line.samples) shouldBeInRange waves
        }
    }

    test("a silent player is silent, and a quieter one quieter") {
        playing { player, output ->
            player.adjust(SoundSettings(isMuted = true))
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(1_500.milliseconds)
            output.line.samples.all { sample -> sample == 0f } shouldBe true
            player.adjust(player.settings.value.copy(volume = 0.5f, isMuted = false))
            player.play()
            delay(1_500.milliseconds)
            val peak = output.line.samples.max()
            peak.near(value = 0.125f, reach = 0.001f)
        }
    }

    test("sounds of another shape go through the line of the first") {
        playing { player, output ->
            val mono = AudioFormat(sampleRate = 16_000, channels = 1)
            val samples = Waves.sine(frames = 16_000, format = mono)
            val second = PlayerItem(id = "b", source = Waves.sourceOf(samples = samples, format = mono))
            player.load(listOf(item(id = "a", frames = SECOND), second))
            player.play()
            delay(3.seconds)
            output.lines shouldHaveSize 1
            val waves = 796..804
            output.line.samples.size shouldBe SECOND * 2 * 2
            crossings(output.line.samples) shouldBeInRange waves
        }
    }

    test("what is heard can be drawn, and the device is not asked for it") {
        playing { player, output ->
            val frames = 1_000
            player.heard(frames) shouldBe null
            player.load(listOf(item(id = "a", frames = SECOND)))
            player.play()
            delay(500.milliseconds)
            val block = player.heard(frames).shouldNotBeNull()
            block.frames shouldBe frames
            val peak = block.toFloatArray().max()
            peak.near(value = 0.5f, reach = 0.001f)
            val asked = output.line.asked
            player.heard(frames)?.toFloatArray() shouldBe block.toFloatArray()
            output.line.asked shouldBe asked
        }
    }

    test("an empty queue plays nothing") {
        playing { player, output ->
            player.load(emptyList())
            player.play()
            delay(100.milliseconds)
            player.now shouldBe PlayerState()
            output.lines shouldHaveSize 0
        }
    }
}) {
    private companion object {
        const val SECOND: Int = 8_000
        val AudioPlayer.now: PlayerState get() = state.value

        suspend fun item(id: String, frames: Int = SECOND, start: Int = 0): PlayerItem =
            PlayerItem(id = id, source = Waves.sourceOf(Waves.sine(frames = frames, start = start)))

        fun Duration.near(other: Duration, reach: Long = 40) {
            val middle = other.inWholeMilliseconds
            inWholeMilliseconds shouldBeInRange middle - reach..middle + reach
        }

        fun FloatArray.matches(other: FloatArray, from: Int = 400) {
            val last = minOf(a = size, b = other.size)
            (from..<last).maxOf { index -> abs(this[index] - other[index]) }.near(0f)
        }

        fun crossings(samples: FloatArray): Int = (2..<samples.size step 2).count { index ->
            samples[index - 2] < 0f && samples[index] >= 0f
        }

        fun playing(block: suspend TestScope.(AudioPlayer, FakeOutput) -> Unit) = runTest {
            val output = FakeOutput(testTimeSource)
            val decoders = AudioDecoders(isAskingSystem = false)
            val context = StandardTestDispatcher(testScheduler)
            AudioPlayer(output = output, decoders = decoders, context = context).use { player ->
                block(player, output)
            }
        }
    }
}
