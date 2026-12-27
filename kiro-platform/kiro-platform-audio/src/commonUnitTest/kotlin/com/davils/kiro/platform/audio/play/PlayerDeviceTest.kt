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
import com.davils.kiro.platform.audio.fixture.FakeLine
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.itemOf
import com.davils.kiro.platform.audio.fixture.matches
import com.davils.kiro.platform.audio.fixture.now
import com.davils.kiro.platform.audio.fixture.playing
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withContexts
import io.kotest.datatest.withTests
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class PlayerDeviceTest : FunSpec({
    context("what is asked for after the device was taken away is played on another one") {
        withContexts(nameFn = { [name, _] -> name }, losses) { [_, lose] ->
            withTests(nameFn = { [name, _] -> name }, commands) { [_, wanted] ->
                playing { player, output ->
                    player.load(listOf(itemOf(FIRST), itemOf(id = SECOND, start = SHIFT)))
                    player.play()
                    delay(HEARD)
                    player.select(0)
                    player.play()
                    delay(HEARD)
                    player.pause()
                    delay(HEARD)
                    lose(output.line)
                    wanted.command(player)
                    player.play()
                    delay(400.milliseconds)
                    player.now.item?.id shouldBe wanted.id
                    player.now.status shouldBe PlayerStatus.Playing
                    output.lines shouldHaveSize 2
                    val expected = Waves.sine(frames = FRAMES, start = wanted.start)
                    output.line.samples.matches(expected)
                }
            }
        }
    }

    context("a queue that is played again after the device was taken away is heard as a whole") {
        withTests(nameFn = { [name, _] -> name }, losses) { [_, lose] ->
            playing { player, output ->
                player.load(listOf(itemOf(FIRST)))
                player.play()
                delay(ENDED)
                player.now.status shouldBe PlayerStatus.Ended
                lose(output.line)
                player.play()
                delay(ENDED)
                player.now.status shouldBe PlayerStatus.Ended
                output.lines shouldHaveSize 2
                output.line.samples.size shouldBe FRAMES * 2
                output.line.samples.matches(Waves.sine(FRAMES))
            }
        }
    }

    test("a sound whose device is gone keeps its place until there is another one") {
        playing { player, output ->
            player.load(listOf(itemOf(FIRST)))
            player.play()
            delay(500.milliseconds)
            output.isMissing = true
            output.line.isLost = true
            delay(1.seconds)
            val lost = player.now
            lost.status shouldBe PlayerStatus.Failed
            lost.failure?.reason shouldBe AudioFailureReason.NoDevice
            (lost.position > HEARD) shouldBe true
            output.isMissing = false
            player.play()
            delay(100.milliseconds)
            player.now.status shouldBe PlayerStatus.Playing
            (player.now.position > lost.position) shouldBe true
            val start = (lost.position.inWholeMicroseconds * FRAMES / 1.seconds.inWholeMicroseconds).toInt()
            output.line.samples.matches(Waves.sine(frames = FRAMES, start = start), from = 1_000)
        }
    }
}) {
    private class Wanted(val id: String, val start: Int, val command: (AudioPlayer) -> Unit)

    private companion object {
        const val FIRST: String = "a"
        const val SECOND: String = "b"
        const val FRAMES: Int = 8_000
        const val SHIFT: Int = 5
        const val PART: Int = 2_000
        val HEARD: Duration = 300.milliseconds
        val ENDED: Duration = 1_500.milliseconds

        val losses: List<Pair<String, (FakeLine) -> Unit>> = listOf(
            "a line that fails at once" to { line -> line.isLost = true },
            "a line that fails when it is written to" to { line -> line.isRefusing = true },
        )

        val commands: List<Pair<String, Wanted>> = listOf(
            "select" to Wanted(id = SECOND, start = SHIFT) { player -> player.select(1) },
            "next" to Wanted(id = SECOND, start = SHIFT) { player -> player.next() },
            "seek" to Wanted(id = FIRST, start = PART) { player -> player.seek(250.milliseconds) },
        )
    }
}
