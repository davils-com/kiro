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
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ExactDecoder
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.decode.internal.system.systemDecoderOf
import com.davils.kiro.platform.audio.fixture.FragileReader
import com.davils.kiro.platform.audio.fixture.Lure
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.isCodecTest
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

class SystemCodecTest : FunSpec({
    test("ALAC decodes to exactly the samples that were encoded").config(enabled = isCodecTest) {
        val sound = sound(LOSSLESS)
        sound.info.codec shouldBe AudioCodec.Alac
        sound.info.container shouldBe AudioContainer.Mp4
        sound.samples.toList() shouldBe Sounds.of(PLAIN).samples.toList()
    }

    test("AAC keeps the sound and its length").config(enabled = isCodecTest) {
        val sound = sound("tone.m4a")
        val reference = Sounds.of("tone.m4a.wav")
        sound.info.codec shouldBe AudioCodec.Aac
        sound.info.format shouldBe reference.info.format
        sound.samples.size shouldBe reference.samples.size
        sound.meanDifference(reference) shouldBeLessThan TOLERANCE
    }

    test("a bare AAC stream has a sound too").config(enabled = isCodecTest) {
        val sound = sound("tone.aac")
        sound.info.codec shouldBe AudioCodec.Aac
        sound.info.container shouldBe AudioContainer.Other
        (sound.samples.size >= Sounds.of(PLAIN).samples.size) shouldBe true
    }

    test("Ogg Opus has its sound and its length").config(enabled = isCodecTest) {
        val sound = sound("tone.opus")
        sound.info.codec shouldBe AudioCodec.Opus
        sound.info.container shouldBe AudioContainer.Ogg
        sound.info.format.sampleRate shouldBe OPUS_RATE
        sound.samples.size.toLong() shouldBe sound.info.frames?.times(sound.info.format.channels)
    }

    test("a place in the sound is exact").config(enabled = isCodecTest) {
        val whole = sound(LOSSLESS).samples
        open(LOSSLESS).use { decoder ->
            val places = listOf(5_000, 0, 4_097, 8_819)
            places.forEach { place ->
                val moved = decoder.seek(place.toLong())
                moved.getOrNull().shouldNotBeNull()
                Sounds.rest(decoder).toList() shouldBe whole.drop(place * 2)
            }
        }
    }

    test("a source that breaks while the system reads is unreadable, not damaged").config(enabled = isCodecTest) {
        FragileReader(Sounds.sourceOf(LOSSLESS).open()).use { reader ->
            val sound = SystemSound.of(reader).shouldNotBeNull()
            reader.isBroken = true
            val error = shouldThrow<AudioException> { systemDecoderOf(sound) }
            error.failure.reason shouldBe AudioFailureReason.Unreadable
        }
    }

    test("a list of addresses is no sound and loads nothing").config(enabled = isCodecTest) {
        Lure().use { lure ->
            val decoders = AudioDecoders()
            lure.lists.forEach { list ->
                val opened = decoders.open(mediaSourceOf(ByteString(list.encodeToByteArray())))
                opened.failureOrNull()?.reason shouldBe AudioFailureReason.UnknownFormat
            }
            lure.visits shouldBe 0
        }
    }

    test("what the system does not know is not opened").config(enabled = isCodecTest) {
        val reader = Sounds.sourceOf(PLAIN).open()
        val sound = SystemSound.of(reader).shouldNotBeNull()
        sound.codec shouldBe null
        sound.container shouldBe AudioContainer.Other
    }
}) {
    private companion object {
        const val TOLERANCE: Double = 0.001
        const val OPUS_RATE: Int = 48_000
        const val LOSSLESS: String = "lossless.m4a"
        const val PLAIN: String = "plain.flac.wav"

        suspend fun open(name: String): AudioDecoder {
            val reader = Sounds.sourceOf(name).open()
            val sound = SystemSound.of(reader).shouldNotBeNull()
            return ExactDecoder(raw = systemDecoderOf(sound).shouldNotBeNull(), reader = reader)
        }

        suspend fun sound(name: String): Sounds = open(name).use { decoder -> Sounds.of(decoder) }
    }
}
