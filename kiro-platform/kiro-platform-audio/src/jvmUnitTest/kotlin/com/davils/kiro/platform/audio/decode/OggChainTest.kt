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

import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.fixture.OggPages
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.math.abs

class OggChainTest : FunSpec({
    context("a sound that is followed by one of the same shape plays both, as often as somebody asks") {
        withTests(listOf(STEREO, "packed.oga")) { name ->
            val once = Sounds.of(name)
            val file = Sounds.bytesOf(name)
            val both = once.samples + once.samples
            Waves.open(Waves.sourceOf(file + OggPages.renumbered(file = file, stream = 9L))).use { decoder ->
                decoder.info.frames.shouldBeNull()
                Sounds.rest(decoder).toList() shouldBe both.toList()
                val moved = decoder.seek(PLACE)
                moved.getOrNull().shouldNotBeNull()
                val rest = Sounds.rest(decoder)
                val start = both.size - rest.size
                start shouldBe PLACE.toInt() * once.info.format.channels
                val largest = rest.indices.maxOf { index -> abs(rest[index] - both[start + index]) }
                largest.near(value = 0f, reach = 0.00001f)
            }
        }
    }

    test("a sound that is followed by one of another shape ends in a value") {
        val once = Sounds.of(STEREO)
        val file = Sounds.bytesOf(STEREO) + Sounds.bytesOf("single.ogg")
        Waves.open(Waves.sourceOf(file)).use { decoder ->
            val [frames, failure] = consumed(decoder)
            failure?.reason shouldBe AudioFailureReason.Unsupported
            frames shouldBe once.info.frames
        }
    }
}) {
    private companion object {
        const val STEREO: String = "stereo.ogg"
        const val PLACE: Long = 700L

        suspend fun consumed(decoder: AudioDecoder): Pair<Long, AudioFailure?> {
            var frames = 0L
            var read = decoder.read()
            while (read.getOrNull() != null) {
                frames += read.getOrNull()?.frames ?: 0
                read = decoder.read()
            }
            return frames to read.failureOrNull()
        }
    }
}
