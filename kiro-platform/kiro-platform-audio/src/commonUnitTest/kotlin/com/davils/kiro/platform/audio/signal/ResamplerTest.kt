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

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.signal.internal.Resampler
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.math.pow
import kotlin.math.sqrt

class ResamplerTest : FunSpec({
    context("a tone stays the same tone") {
        val rates = listOf(
            44_100 to 48_000,
            48_000 to 44_100,
            8_000 to 48_000,
            96_000 to 16_000,
            44_100 to 44_101,
        )
        withTests(rates) { [from, to] ->
            val resampler = Resampler(channels = 1, from = from, to = to)
            val source = tone(frames = from / 2, rate = from).toList()
            val pieces = source.chunked(PIECE).map { piece -> resampler.process(piece.toFloatArray()) }
            val samples = (pieces + resampler.finish()).fold(FloatArray(0)) { all, piece -> all + piece }
            val expected = tone(frames = samples.size, rate = to)
            samples.size shouldBe (from / 2L * to + from - 1).div(from).toInt()
            val edge = to / 20
            val inner = edge..<samples.size - edge
            val power = inner.sumOf { index -> (samples[index] - expected[index]).toDouble().pow(2) }
            sqrt(power / inner.count()) shouldBeLessThan NOISE
        }
    }

    test("what the new rate cannot hold is gone") {
        val format = AudioFormat(sampleRate = 48_000, channels = 1)
        val source = Waves.sine(frames = format.sampleRate, frequency = 15_000.0, format = format)
        val samples = Resampler(channels = 1, from = 48_000, to = 16_000).process(source)
        samples.drop(PIECE).maxOf { sample -> sample.toDouble() } shouldBeLessThan REST
    }
}) {
    private companion object {
        const val PIECE: Int = 777
        const val NOISE: Double = 0.00002
        const val REST: Double = 0.0001

        fun tone(frames: Int, rate: Int): FloatArray =
            Waves.sine(frames = frames, frequency = 1_000.0, format = AudioFormat(sampleRate = rate, channels = 1))
    }
}
