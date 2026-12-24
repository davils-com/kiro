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
import com.davils.kiro.platform.audio.fixture.Sounds
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe

class ReferenceTest : FunSpec({
    context("FLAC decodes to exactly the samples that were encoded") {
        withTests(listOf("plain.flac", "deep.flac", "byte.flac", "six.flac")) { name ->
            val sound = Sounds.of(name)
            val reference = referenceOf(name)
            sound.info.codec shouldBe AudioCodec.Flac
            sound.info.format shouldBe reference.info.format
            sound.info.bitDepth shouldBe reference.info.bitDepth
            val digest = Sounds.bytesOf(name).copyOfRange(fromIndex = DIGEST_START, toIndex = DIGEST_END)
            sound.digest() shouldBe digest.toHexString()
        }
    }

    context("Vorbis decodes to what libvorbis gives") {
        withTests(listOf("stereo.ogg", "single.ogg", "slow.ogg", "surround.ogg", "rich.ogg")) { name ->
            val sound = Sounds.of(name)
            val reference = referenceOf(name)
            sound.info.codec shouldBe AudioCodec.Vorbis
            sound.info.format shouldBe reference.info.format
            sound.info.frames shouldBe sound.samples.size.toLong() / sound.info.format.channels
            sound.largestDifference(reference) shouldBeLessThan TOLERANCE
        }
    }

    context("MP3 decodes to what mpg123 gives") {
        withTests(listOf("joint.mp3", "variable.mp3", "mono.mp3", "half.mp3", "quarter.mp3", "low.mp3")) { name ->
            val sound = Sounds.of(name)
            val reference = referenceOf(name)
            sound.info.codec shouldBe AudioCodec.Mp3
            sound.info.format shouldBe reference.info.format
            sound.samples.size shouldBe reference.samples.size
            sound.largestDifference(reference) shouldBeLessThan TOLERANCE
        }
    }
}) {
    private companion object {
        const val DIGEST_START: Int = 26
        const val DIGEST_END: Int = 42
        const val TOLERANCE: Double = 4.0 / 65_536.0

        suspend fun referenceOf(name: String): Sounds = Sounds.of("$name.wav")
    }
}
