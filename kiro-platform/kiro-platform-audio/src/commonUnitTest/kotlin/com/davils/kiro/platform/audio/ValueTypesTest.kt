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

package com.davils.kiro.platform.audio

import com.davils.kiro.platform.audio.fixture.ValueSamples
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.play.Equalizer
import com.davils.kiro.platform.audio.play.EqualizerBand
import com.davils.kiro.platform.audio.play.SoundSettings
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldStartWith

class ValueTypesTest : FunSpec({
    context("every value type") {
        ValueSamples.all.forEach { sample ->
            test("${sample.name} equals its copy and differs from a copy with a changed value") {
                sample.copy shouldBe sample.value
                sample.copy.hashCode() shouldBe sample.value.hashCode()
                sample.changed shouldNotBe sample.value
                sample.value shouldNotBe Any()
            }

            test("${sample.name} describes itself by its name and values") {
                sample.value.toString() shouldStartWith sample.name
            }
        }
    }

    test("a value outside its range is refused") {
        val bands = List(33) { EqualizerBand(frequency = 1f, gain = 0f) }
        shouldThrow<IllegalArgumentException> { AudioFormat(sampleRate = 0, channels = 1) }
        shouldThrow<IllegalArgumentException> { AudioFormat(sampleRate = 8_000, channels = 0) }
        shouldThrow<IllegalArgumentException> { SoundSettings(volume = 2f) }
        shouldThrow<IllegalArgumentException> { SoundSettings(speed = 0f) }
        shouldThrow<IllegalArgumentException> { EqualizerBand(frequency = 0f, gain = 0f) }
        shouldThrow<IllegalArgumentException> { EqualizerBand(frequency = 1f, gain = 99f) }
        shouldThrow<IllegalArgumentException> { EqualizerBand(frequency = 1f, gain = 0f, quality = 0f) }
        shouldThrow<IllegalArgumentException> { Equalizer(gain = 99f) }
        shouldThrow<IllegalArgumentException> { Equalizer(bands) }
    }

    test("a device keeps what it is not told to change") {
        AudioDevice(id = "a", name = "A").copy(name = "B") shouldBe AudioDevice(id = "a", name = "B")
    }
})
