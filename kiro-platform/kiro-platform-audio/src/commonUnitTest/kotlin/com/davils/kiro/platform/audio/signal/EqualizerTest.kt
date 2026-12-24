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

package com.davils.kiro.platform.audio.signal

import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kiro.platform.audio.play.Equalizer
import com.davils.kiro.platform.audio.play.EqualizerBand
import com.davils.kiro.platform.audio.signal.internal.EqualizerFilter
import com.davils.kiro.platform.audio.signal.internal.Limiter
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeLessThanOrEqual

class EqualizerTest : FunSpec({
    test("a band changes its own frequencies and leaves the others") {
        val equalizer = Equalizer(listOf(EqualizerBand(frequency = 1_000f, gain = 6f)))
        loudness(frequency = 1_000.0, equalizer = equalizer).near(value = 1.995f, reach = 0.03f)
        loudness(frequency = 50.0, equalizer = equalizer).near(value = 1f, reach = 0.02f)
        loudness(frequency = 1_000.0, equalizer = Equalizer(gain = -6f)).near(value = 0.501f, reach = 0.02f)
    }

    test("an equalizer refuses what makes no sense") {
        shouldThrow<IllegalArgumentException> { EqualizerBand(frequency = 0f, gain = 0f) }
        shouldThrow<IllegalArgumentException> { EqualizerBand(frequency = 100f, gain = 30f) }
        shouldThrow<IllegalArgumentException> { EqualizerBand(frequency = 100f, gain = 0f, quality = 0f) }
        shouldThrow<IllegalArgumentException> { Equalizer(gain = -30f) }
    }

    test("nothing leaves the limiter louder than allowed") {
        val loud = Waves.sine(RATE).map { sample -> sample * 2 * 2 }
        val samples = loud.toFloatArray()
        Limiter(channels = 2, sampleRate = RATE).process(samples)
        samples.max() shouldBeLessThanOrEqual LOUDEST
        samples.max().near(value = 1f, reach = 0.01f)
    }
}) {
    private companion object {
        const val RATE: Int = 8_000
        const val LOUDEST: Float = 1.0001f

        fun loudness(frequency: Double, equalizer: Equalizer): Float {
            val filter = EqualizerFilter(channels = 2, sampleRate = RATE)
            filter.shape(equalizer)
            val samples = Waves.sine(frames = RATE, frequency = frequency)
            filter.process(samples)
            return samples.drop(RATE).max() * 2
        }
    }
}
