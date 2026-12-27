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

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.fixture.LentSource
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.itemOf
import com.davils.kiro.platform.audio.fixture.matches
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kiro.platform.audio.fixture.now
import com.davils.kiro.platform.audio.fixture.playing
import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.follow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class PlayerRestTest : FunSpec({
    context("a pause after the end changes nothing for the next start") {
        withTests(nameFn = { frames -> "$frames frames" }, short) { frames ->
            playing { player, output ->
                player.load(listOf(itemOf(id = FIRST, frames = frames)))
                player.play()
                delay(500.milliseconds)
                player.now.status shouldBe PlayerStatus.Ended
                player.follow(MediaCommand.Pause)
                player.play()
                delay(100.milliseconds)
                player.now.position.near(100.milliseconds)
                delay(400.milliseconds)
                player.now.status shouldBe PlayerStatus.Ended
                output.lines shouldHaveSize 1
                output.line.samples.size shouldBe frames * 2
            }
        }
    }

    test("the device is given back a moment after the end, and a new start is heard as a whole") {
        playing { player, output ->
            player.load(listOf(itemOf(FIRST)))
            player.play()
            delay(1_500.milliseconds)
            output.line.isClosed.shouldBeFalse()
            delay(3.seconds)
            output.line.isClosed.shouldBeTrue()
            player.now.status shouldBe PlayerStatus.Ended
            player.now.position shouldBe 1.seconds
            player.play()
            delay(1_500.milliseconds)
            output.lines shouldHaveSize 2
            output.line.samples.size shouldBe FRAMES * 2
            output.line.samples.matches(Waves.sine(FRAMES))
        }
    }

    test("the device is given back when the queue is emptied, and kept while a sound is held") {
        playing { player, output ->
            player.load(listOf(itemOf(FIRST)))
            player.play()
            delay(500.milliseconds)
            player.pause()
            delay(PATIENCE)
            output.line.isClosed.shouldBeFalse()
            player.load(emptyList())
            delay(PATIENCE)
            output.line.isClosed.shouldBeTrue()
            player.now shouldBe PlayerState()
        }
    }

    test("a queue that is arranged before it is heard names what is heard") {
        playing { player, output ->
            val [first, second, third] = listOf(itemOf(FIRST), itemOf(SECOND), itemOf(id = THIRD, start = SHIFT))
            player.load(items = listOf(first, second, third), index = 2, position = 500.milliseconds)
            player.arrange(listOf(third, first, second))
            player.play()
            delay(100.milliseconds)
            player.now.item?.id shouldBe THIRD
            player.now.position.near(600.milliseconds)
            output.line.samples.matches(Waves.sine(frames = FRAMES / 2, start = FRAMES / 2 + SHIFT), from = 1_000)
            delay(1.seconds)
            player.now.item?.id shouldBe FIRST
            player.now.status shouldBe PlayerStatus.Playing
        }
    }

    test("a repetition that is asked for before a sound is heard holds for it") {
        playing { player, _ ->
            player.load(listOf(itemOf(FIRST)))
            delay(100.milliseconds)
            player.repeat(Repetition.One)
            player.play()
            delay(1_500.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
        }
    }

    context("a repeated queue without anything to hear comes to an end") {
        withTests(nameFn = { [repetition, frames] -> "$repetition, $frames frames" }, tiny) { [repetition, frames] ->
            playing { player, _ ->
                val source = LentSource(Waves.bytesOf(Waves.sine(frames)).toByteArray())
                player.load(listOf(FIRST, SECOND).map { id -> PlayerItem(id = id, source = source) })
                player.repeat(repetition)
                player.play()
                delay(1.seconds)
                player.now.status shouldBe PlayerStatus.Ended
                source.opened shouldBeLessThan MOST_OPENED
            }
        }
    }

    test("a sound without a frame is passed over in a repeated queue") {
        playing { player, _ ->
            player.load(listOf(itemOf(FIRST), itemOf(id = SECOND, frames = 0), itemOf(THIRD)))
            player.repeat(Repetition.All)
            player.play()
            delay(1_500.milliseconds)
            player.now.item?.id shouldBe THIRD
            delay(1.seconds)
            player.now.item?.id shouldBe FIRST
        }
    }

    test("a new queue is heard in the quality of its own sounds") {
        playing { player, output ->
            val fine = AudioFormat(sampleRate = 48_000, channels = 2)
            val samples = Waves.sine(frames = fine.sampleRate, frequency = 10_000.0, format = fine)
            val sound = Waves.sourceOf(samples = samples, format = fine)
            player.load(listOf(itemOf(FIRST)))
            player.play()
            delay(500.milliseconds)
            player.load(listOf(PlayerItem(id = SECOND, source = sound)))
            delay(500.milliseconds)
            val first = output.lines.first()
            first.isClosed.shouldBeTrue()
            output.line.format shouldBe fine
            val loudest = output.line.samples.max()
            loudest.near(value = 0.5f, reach = 0.01f)
            player.seek(100.milliseconds)
            delay(100.milliseconds)
            player.load(listOf(itemOf(FIRST)))
            delay(100.milliseconds)
            output.lines shouldHaveSize 2
        }
    }
}) {
    private companion object {
        const val FIRST: String = "a"
        const val SECOND: String = "b"
        const val THIRD: String = "c"
        const val FRAMES: Int = 8_000
        const val SHIFT: Int = 7
        const val MOST_OPENED: Int = 10
        val short: List<Int> = listOf(1_200, 2_400)
        val PATIENCE: Duration = 4.seconds
        val tiny: List<Pair<Repetition, Int>> = listOf(Repetition.One, Repetition.All).flatMap { repetition ->
            listOf(repetition to 0, repetition to 1)
        }
    }
}
