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

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.decode.internal.system.measure.Measure
import com.davils.kiro.platform.audio.decode.internal.system.measure.measureOf
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.source.MediaSource
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private suspend fun <T> opened(source: MediaSource, block: suspend (SystemSound) -> T): T =
    source.open().use { reader -> block(SystemSound.of(reader).shouldNotBeNull()) }

private suspend fun fileOf(name: String): ByteArray = opened(Sounds.sourceOf(name)) { sound -> sound.wholeBytes() }

private const val REACH: Int = 4
private const val REST: Double = 0.5
private const val TABLE: String = "stsz"
private const val COUNT: Int = 13
private const val MORE: Byte = 16

class WholeSoundTest : FunSpec({
    context("a file is measured from its head without decoding it") {
        val files = mapOf(
            "tone.aac" to 0.2,
            "tone.m4a" to 0.2,
            "spectral.aac" to 0.5,
            "spectral.m4a" to 0.5,
            "parametric.m4a" to 0.5,
            "lossless.m4a" to 0.2,
            "tone.opus" to 0.2,
            "fragments.m4a" to 0.2,
        )
        withTests(nameFn = { [name, _] -> name }, files.toList()) { [name, seconds] ->
            opened(Sounds.sourceOf(name)) { sound ->
                val measure = measureOf(bytes = sound.wholeBytes(), codec = sound.codec)
                val stereo = Measure(seconds = 1.0, channels = 2)
                val most = seconds * REACH + REST
                (measure.bytes / stereo.bytes in seconds..most) shouldBe true
            }
        }
    }

    test("a sound that needs more than a gibibyte when it is unpacked is too large") {
        val frame = byteArrayOf(-1, -15, 0x6C, -128, 0, -1, -4)
        val size = 7
        val long = ByteArray(200_000 * size) { index -> frame[index % size] }
        val failure = shouldThrow<AudioException> { opened(Waves.sourceOf(long)) { sound -> sound.wholeBytes() } }
        failure.failure.reason shouldBe AudioFailureReason.TooLarge
    }

    test("an MP4 with more frames than fit into a gibibyte is too large") {
        val file = fileOf("tone.m4a")
        val text = file.latin(index = 0, size = file.size)
        file[text.indexOf(TABLE) + COUNT] = MORE
        val failure = shouldThrow<AudioException> { opened(Waves.sourceOf(file)) { sound -> sound.wholeBytes() } }
        failure.failure.reason shouldBe AudioFailureReason.TooLarge
    }
})
