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

package com.davils.kiro.ui.audio.playback

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.audio.AudioAction
import com.davils.kiro.ui.audio.fixture.HeardSignals
import com.davils.kiro.ui.audio.fixture.Themed
import com.davils.kiro.ui.audio.fixture.rememberHeardSignals
import com.davils.kiro.ui.audio.signal.FrequencyRange
import com.davils.kiro.ui.audio.spectrum.heightOf
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

class HeardSignalsTest : FunSpec({
    test("the visualizers show what is heard, and silence after it") {
        runComposeUiTest {
            val signals = mutableListOf<HeardSignals>()
            mainClock.autoAdvance = false
            setContent {
                Themed {
                    signals += rememberHeardSignals(BANDS)
                }
            }
            val heard = signals.first()
            heard.levels.channels shouldHaveSize 0
            heard.playback.onAction(AudioAction.Play)
            waitUntil(timeoutMillis = PATIENCE) {
                mainClock.advanceTimeByFrame()
                heard.scope.left.size == WINDOW && heard.levels.channels.size == 2
            }
            heard.spectrum.magnitudes.size shouldBe BANDS
            heard.scope.correlation shouldBe 1f
            heard.playback.onAction(AudioAction.Pause)
            waitUntil(timeoutMillis = PATIENCE) {
                mainClock.advanceTimeByFrame()
                heard.levels.channels.isEmpty()
            }
            heard.scope.left.size shouldBe 0
        }
    }

    test("a spectrum has as many bands as are asked for now, while it plays and while it rests") {
        runComposeUiTest {
            val signals = mutableListOf<HeardSignals>()
            var bands by mutableStateOf(BANDS)
            mainClock.autoAdvance = false
            setContent { Themed { signals += rememberHeardSignals(bands) } }

            fun awaits(size: Int) = waitUntil(timeoutMillis = PATIENCE) {
                mainClock.advanceTimeByFrame()
                val now = signals.last()
                now.spectrum.magnitudes.size == size
            }
            awaits(BANDS)
            bands = BANDS * 2
            awaits(BANDS * 2)
            val heard = signals.last()
            heard.playback.onAction(AudioAction.Play)
            waitUntil(timeoutMillis = PATIENCE) {
                mainClock.advanceTimeByFrame()
                val now = signals.last()
                now.levels.channels.size == 2
            }
            bands = BANDS
            awaits(BANDS)
        }
    }

    context("a band stands on the axis at its center") {
        withTests(sizes) { bands ->
            runComposeUiTest {
                val signals = mutableListOf<HeardSignals>()
                setContent { Themed { signals += rememberHeardSignals(bands) } }
                val spectrum = signals.first().spectrum
                val edges = FrequencyRange(lowest = 20f, highest = 20_000f)
                List(bands) { band ->
                    val center = edges.frequencyAt((band + HALF) / bands)
                    val place = spectrum.range.fractionOf(center) * (bands - 1)
                    place shouldBe (band.toFloat() plusOrMinus REACH)
                    val height = heightOf(frequency = center, range = spectrum.range, bands = bands) * bands
                    height shouldBe (band + HALF plusOrMinus REACH)
                }
            }
        }
    }

    test("a single band covers everything") {
        runComposeUiTest {
            val signals = mutableListOf<HeardSignals>()
            setContent { Themed { signals += rememberHeardSignals(1) } }
            val spectrum = signals.first().spectrum
            spectrum.range shouldBe FrequencyRange(lowest = 20f, highest = 20_000f)
            heightOf(frequency = 20f, range = spectrum.range, bands = 1) shouldBe 0f
        }
    }

    test("a channel that clipped is marked until somebody resets it") {
        runComposeUiTest {
            val held = mutableListOf<HeldAudioLevels>()
            val signals = mutableListOf<HeardSignals>()
            mainClock.autoAdvance = false
            setContent {
                Themed {
                    val heard = rememberHeardSignals(BANDS)
                    signals += heard
                    held += rememberHeldAudioLevels(heard.playback)
                }
            }
            val first = signals.first()
            first.playback.onAction(AudioAction.Play)
            waitUntil(timeoutMillis = PATIENCE) {
                mainClock.advanceTimeByFrame()
                val now = held.first()
                now.value.channels.size == 2
            }
            val now = held.first()
            now.value.channels.none { channel -> channel.isClipping } shouldBe true
        }
    }

    test("a spectrum without a band is refused") {
        shouldThrow<IllegalArgumentException> {
            runComposeUiTest {
                setContent { Themed { val _ = rememberHeardSignals(0) } }
            }
        }
    }
}) {
    private companion object {
        const val BANDS: Int = 8
        const val WINDOW: Int = 2_048
        const val HALF: Float = 0.5f
        const val PATIENCE: Long = 10_000L
        const val REACH: Float = 0.001f
        val sizes: List<Int> = listOf(BANDS, BANDS * 4)
    }
}
