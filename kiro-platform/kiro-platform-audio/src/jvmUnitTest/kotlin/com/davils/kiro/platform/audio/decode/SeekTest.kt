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

import com.davils.kiro.platform.audio.fixture.Dice
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.math.abs

class SeekTest : FunSpec({
    context("every place gives the same samples as reading up to it") {
        withTests(files) { name ->
            val whole = Sounds.of(name)
            val channels = whole.info.format.channels
            val frames = whole.samples.size / channels
            val dice = Dice(7)
            Waves.open(Sounds.sourceOf(name)).use { decoder ->
                val places = listOf(0, frames - 1, frames, frames + 5, 0, 1) + List(20) { dice.next(frames) }
                places.forEach { place ->
                    val moved = decoder.seek(place.toLong())
                    moved.getOrNull().shouldNotBeNull()
                    val rest = Sounds.rest(decoder)
                    val start = place.coerceAtMost(frames) * channels
                    rest.size shouldBe whole.samples.size - start
                    val largest = rest.indices.maxOfOrNull { index -> abs(rest[index] - whole.samples[start + index]) }
                    (largest ?: 0f).near(value = 0f, reach = 0.00001f)
                }
            }
        }
    }
}) {
    private companion object {
        val files: List<String> = listOf(
            "plain.flac",
            "six.flac",
            "packed.oga",
            "joint.mp3",
            "variable.mp3",
            "half.mp3",
            "long.mp3",
            "stereo.ogg",
            "slow.ogg",
            "long.ogg",
            "plain.flac.wav",
        )
    }
}
