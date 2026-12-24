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

import com.davils.kiro.platform.audio.fixture.OggPages
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.math.abs

class OggPlacesTest : FunSpec({
    context("a sound whose places do not begin at zero is whole and finds every place") {
        val shifts = listOf(441_000L, 1L shl 40)
        withTests(shifts) { by ->
            matches(file = OggPages.moved(file = Sounds.bytesOf(NAME), by = by), cut = 0)
        }
    }

    test("what lies in front of the first place is cut off") {
        matches(file = OggPages.moved(file = Sounds.bytesOf(NAME), by = -CUT.toLong()), cut = CUT)
    }

    test("a sound whose last page does not say so has its length all the same") {
        matches(file = OggPages.unended(Sounds.bytesOf(NAME)), cut = 0)
    }
}) {
    private companion object {
        const val NAME: String = "long.ogg"
        const val CUT: Int = 1_000

        suspend fun matches(file: ByteArray, cut: Int) {
            val whole = Sounds.of(NAME)
            val channels = whole.info.format.channels
            val frames = whole.samples.size / channels - cut
            Waves.open(Waves.sourceOf(file)).use { decoder ->
                val places = listOf(0, 1, frames / 3, frames - 1, frames, 7)
                decoder.info.frames shouldBe frames.toLong()
                places.forEach { place ->
                    val moved = decoder.seek(place.toLong())
                    moved.getOrNull().shouldNotBeNull()
                    val rest = Sounds.rest(decoder)
                    val start = (cut + place) * channels
                    rest.size shouldBe whole.samples.size - start
                    val largest = rest.indices.maxOfOrNull { index -> abs(rest[index] - whole.samples[start + index]) }
                    (largest ?: 0f).near(value = 0f, reach = 0.00001f)
                }
            }
        }
    }
}
