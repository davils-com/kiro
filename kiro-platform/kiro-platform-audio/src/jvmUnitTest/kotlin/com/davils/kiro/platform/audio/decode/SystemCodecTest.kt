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
import com.davils.kiro.platform.audio.fixture.Heard
import com.davils.kiro.platform.audio.fixture.Lure
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.isCodecTest
import com.davils.kiro.platform.audio.output.internal.DesktopSystem
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.plusOrMinus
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

    test("HE-AAC has its full rate and both channels").config(enabled = isCodecTest) {
        val names = listOf("spectral", "parametric").flatMap { name -> listOf("$name.m4a", "$name.aac") }
        names.forEach { name ->
            val sound = sound(name)
            withClue(name) {
                sound.info.codec shouldBe AudioCodec.Aac
                sound.info.format shouldBe Sounds.of(PLAIN).info.format
                sound.pitchOf(channel = 0) shouldBe (LOW plusOrMinus LOW * TUNING)
                sound.pitchOf(channel = 1) shouldBe (HIGH plusOrMinus HIGH * TUNING)
            }
        }
    }

    test("Windows does not open an Ogg file").config(enabled = isCodecTest && isWindows) {
        val opened = AudioDecoders().open(Sounds.sourceOf(OPUS))
        opened.failureOrNull()?.reason shouldBe AudioFailureReason.Unsupported
    }

    test("Ogg Opus has its sound and its length").config(enabled = isCodecTest && !isWindows) {
        val sound = sound(OPUS)
        sound.info.codec shouldBe AudioCodec.Opus
        sound.info.container shouldBe AudioContainer.Ogg
        sound.info.format.sampleRate shouldBe OPUS_RATE
        sound.samples.size.toLong() shouldBe sound.info.frames?.times(sound.info.format.channels)
    }

    test("a place in the sound is exact").config(enabled = isCodecTest) {
        isExact(LOSSLESS)
    }

    test("a place in a sound that begins late counts from its first frame").config(enabled = isCodecTest) {
        isExact(LATE)
        sound(LATE).samples shouldBe sound(LOSSLESS).samples
    }

    test("the silence before a sound does not count for its length").config(enabled = isCodecTest && !isWindows) {
        open(LATE).use { decoder -> decoder.info.frames shouldBe FRAMES }
    }

    test("a sound in fragments is heard to its end or not opened at all").config(enabled = isCodecTest) {
        val opened = AudioDecoders().open(Sounds.sourceOf(FRAGMENTS))
        val sound = opened.getOrNull()?.use { decoder -> Sounds.of(decoder) }
        val isRefused = opened.failureOrNull()?.reason == AudioFailureReason.Unsupported
        (isRefused || sound.shouldNotBeNull().seconds >= 1.0) shouldBe true
    }

    test("a place behind the first fragment is found").config(enabled = isCodecTest && !isWindows) {
        val places = listOf(30_000, 10_000, 40_000)
        listOf(FRAGMENTS, "broken.m4a").forEach { name ->
            val whole = sound(name)
            (whole.seconds >= 1.0) shouldBe true
            open(name).use { decoder ->
                places.forEach { place ->
                    val moved = decoder.seek(place.toLong())
                    moved.getOrNull().shouldNotBeNull()
                    withClue("$name at $place") {
                        Sounds.of(decoder).meanDifference(whole.from(place)) shouldBeLessThan SLIP
                    }
                }
            }
        }
    }

    test("a recording that broke off is heard to its end").config(enabled = isCodecTest && !isWindows) {
        (sound("cut.m4a").seconds >= 1.0) shouldBe true
    }

    test("a channel in the middle stays in the middle").config(enabled = isCodecTest) {
        listOf("center.m4a", "center.aac").forEach { name ->
            val sound = sound(name)
            withClue(name) {
                sound.info.format.channels shouldBe places.size
                places.forEachIndexed { channel, pitch ->
                    sound.pitchOf(channel) shouldBe (pitch plusOrMinus pitch * TUNING)
                }
            }
        }
    }

    test("a sound that changes its shape ends with a failure").config(enabled = isCodecTest) {
        val file = Sounds.bytesOf("tone.aac") + Sounds.bytesOf("center.aac")
        val opened = AudioDecoders(isAskingSystem = true).open(Waves.sourceOf(file))
        val refused = opened.failureOrNull()?.reason
        val _ = opened.getOrNull()?.close()
        val reason = refused ?: Heard.of(file = file, isAskingSystem = true).reason
        (reason in changed) shouldBe true
    }

    test("a codec the system does not know is not supported").config(enabled = isCodecTest) {
        val opened = AudioDecoders().open(Waves.sourceOf(Waves.foreign()))
        opened.failureOrNull()?.reason shouldBe AudioFailureReason.Unsupported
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
        const val SLIP: Double = 0.02
        const val TUNING: Double = 0.02
        const val LOW: Double = 440.0
        const val HIGH: Double = 660.0
        const val OPUS_RATE: Int = 48_000
        const val OPUS: String = "tone.opus"
        const val LOSSLESS: String = "lossless.m4a"
        const val LATE: String = "late.m4a"
        const val FRAMES: Long = 8_820L
        const val FRAGMENTS: String = "fragments.m4a"
        const val PLAIN: String = "plain.flac.wav"

        val places: List<Double> = listOf(600.0, 900.0, 300.0, 1_200.0, 1_200.0)
        val exact: List<Int> = listOf(5_000, 0, 4_097, 8_819)
        val changed: Set<AudioFailureReason> = setOf(AudioFailureReason.Unsupported, AudioFailureReason.Damaged)

        val isWindows: Boolean = DesktopSystem.current == DesktopSystem.Windows

        suspend fun open(name: String): AudioDecoder {
            val reader = Sounds.sourceOf(name).open()
            val sound = SystemSound.of(reader).shouldNotBeNull()
            return ExactDecoder(raw = systemDecoderOf(sound).shouldNotBeNull(), reader = reader)
        }

        suspend fun isExact(name: String) {
            val whole = sound(name).samples
            open(name).use { decoder ->
                exact.forEach { place ->
                    val moved = decoder.seek(place.toLong())
                    moved.getOrNull().shouldNotBeNull()
                    withClue("$name at $place") { Sounds.rest(decoder).toList() shouldBe whole.drop(place * 2) }
                }
            }
        }

        suspend fun sound(name: String): Sounds = open(name).use { decoder -> Sounds.of(decoder) }
    }
}
