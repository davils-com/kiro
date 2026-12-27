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

import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.itemOf
import com.davils.kiro.platform.audio.fixture.matches
import com.davils.kiro.platform.audio.fixture.now
import com.davils.kiro.platform.audio.fixture.playing
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withContexts
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val RATE: Int = 8
private val LONG: Duration = 30.seconds
private val lengths: List<Duration> = listOf(300.milliseconds, 3.seconds)

private fun framesOf(length: Duration): Int = (length.inWholeMilliseconds * RATE).toInt()

class PlayerHeldTest : FunSpec({
    context("a sound the system holds back") {
        withContexts(lengths) { length ->
            test("is neither playing nor over, and is heard as soon as it is allowed") {
                playing { player, output ->
                    val seen = mutableListOf<PlayerState>()
                    val watching = launch { player.state.collect { state -> seen += state } }
                    output.isHolding = true
                    player.load(listOf(itemOf(id = "alarm", frames = framesOf(length))))
                    player.play()
                    delay(LONG)
                    seen.map { state -> state.status }.toSet() shouldBe setOf(PlayerStatus.Loading)
                    player.now.isHeld shouldBe true
                    player.now.position shouldBe Duration.ZERO
                    output.lines shouldHaveSize 1

                    output.line.isHeld = false
                    delay(100.milliseconds)
                    player.now.status shouldBe PlayerStatus.Playing
                    player.now.isHeld shouldBe false
                    delay(length + 1.seconds)
                    player.now.status shouldBe PlayerStatus.Ended
                    output.lines shouldHaveSize 1
                    output.line.samples.matches(Waves.sine(framesOf(length)))
                    watching.cancel()
                }
            }

            test("can be paused and is no longer held then") {
                playing { player, output ->
                    output.isHolding = true
                    player.load(listOf(itemOf(id = "alarm", frames = framesOf(length))))
                    player.play()
                    delay(LONG)
                    player.pause()
                    delay(100.milliseconds)
                    player.now.status shouldBe PlayerStatus.Paused
                    player.now.isHeld shouldBe false
                    player.play()
                    delay(100.milliseconds)
                    player.now.status shouldBe PlayerStatus.Loading
                    player.now.isHeld shouldBe true
                }
            }
        }
    }
})
