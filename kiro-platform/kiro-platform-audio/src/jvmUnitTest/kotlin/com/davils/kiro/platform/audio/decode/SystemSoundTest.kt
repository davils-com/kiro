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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.Waves
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class SystemSoundTest : FunSpec({
    test("the head of a file tells its container and its codec") {
        kindOf(TONE) shouldBe (AudioContainer.Mp4 to AudioCodec.Aac)
        kindOf("lossless.m4a") shouldBe (AudioContainer.Mp4 to AudioCodec.Alac)
        kindOf(OPUS) shouldBe (AudioContainer.Ogg to AudioCodec.Opus)
        kindOf("stereo.ogg") shouldBe (AudioContainer.Ogg to null)
        kindOf("tone.aac") shouldBe (AudioContainer.Other to AudioCodec.Aac)
        kindOf("plain.flac.wav") shouldBe (AudioContainer.Other to null)
    }

    test("a file that is too short is no sound") {
        val source = Waves.sourceOf(ByteArray(2))
        source.open().use { reader -> SystemSound.of(reader).shouldBeNull() }
    }

    test("only a container with an exact length gives the count of frames") {
        val frames = 2L * Waves.format.sampleRate
        framesOf(name = TONE, length = 2.seconds) shouldBe frames
        framesOf(name = TONE, length = null).shouldBeNull()
        framesOf(name = "tone.aac", length = 2.seconds).shouldBeNull()
        framesOf(name = FRAGMENTS, length = 2.seconds).shouldBeNull()
    }

    test("what the system calls the length of a sound in fragments may be that of the first of them") {
        listOf(FRAGMENTS, "broken.m4a").forEach { name -> lengthOf(name = name, told = 2.seconds) shouldBe null }
        listOf(TONE, OPUS).forEach { name -> lengthOf(name = name, told = 2.seconds) shouldBe 2.seconds }
        listOf(null, Duration.ZERO).forEach { told -> lengthOf(name = TONE, told = told) shouldBe null }
    }

    test("a file tells what its encoder put before and behind the sound") {
        cutOf(TONE) shouldBe (PRIMING to 200.milliseconds)
        cutOf("spectral.m4a") shouldBe (2 * PRIMING to 500.milliseconds)
        cutOf("lossless.m4a") shouldBe (0L to 200.milliseconds)
        cutOf(FRAGMENTS) shouldBe (PRIMING to null)
        cutOf(OPUS).shouldBeNull()
    }
}) {
    private companion object {
        const val TONE: String = "tone.m4a"
        const val OPUS: String = "tone.opus"
        const val FRAGMENTS: String = "fragments.m4a"
        const val PRIMING: Long = 2_112L

        val format: AudioFormat = AudioFormat(sampleRate = 44_100, channels = 2)

        suspend fun soundOf(name: String): SystemSound {
            val source = Sounds.sourceOf(name)
            return source.open().use { reader -> SystemSound.of(reader).shouldNotBeNull() }
        }

        suspend fun kindOf(name: String): Pair<AudioContainer, AudioCodec?> {
            val sound = soundOf(name)
            return sound.container to sound.codec
        }

        suspend fun lengthOf(name: String, told: Duration?): Duration? {
            val sound = soundOf(name)
            return sound.lengthOf(told)
        }

        suspend fun framesOf(name: String, length: Duration?): Long? {
            val sound = soundOf(name)
            return sound.framesOf(length = length, format = Waves.format)
        }

        suspend fun cutOf(name: String): Pair<Long, Duration?>? {
            val sound = soundOf(name)
            return sound.cut?.let { cut -> cut.leadOf(format) to cut.length }
        }
    }
}
