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

package com.davils.kiro.platform.audio.analyze

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.seconds

class AudioAnalyzerTest : FunSpec({
    val format = AudioFormat(sampleRate = 48_000, channels = 2)
    val analyzer = AudioAnalyzer()

    test("a sine has its peak and its mean") {
        val levels = analyzer.levels(AudioBlock(Waves.format, Waves.sine(SECOND)))
        levels shouldHaveSize 2
        levels[0].peak.near(PEAK)
        levels[0].mean.near(PEAK / sqrt(2f))
        levels[1] shouldBe levels[0]
    }

    test("the correlation tells the same from the opposite") {
        fun correlation(vararg samples: Float): Float = analyzer.correlation(AudioBlock(Waves.format, samples))
        val same = correlation(0.5f, 0.5f, -0.2f, -0.2f)
        val opposite = correlation(0.5f, -0.5f, -0.2f, 0.2f)
        same.near(1f)
        opposite.near(-1f)
        correlation(1f, 0f, 0f, 1f) shouldBe 0f
        correlation(0f, 0f) shouldBe 0f
        val mono = AudioFormat(sampleRate = SECOND, channels = 1)
        analyzer.correlation(AudioBlock(mono, floatArrayOf(1f))) shouldBe 1f
    }

    test("a tone stands in its own band") {
        val block = AudioBlock(format, Waves.sine(frames = 5_000, frequency = 1_000.0, format = format))
        val bands = analyzer.spectrum(block = block, bands = 30)
        val own = 16
        bands.withIndex().maxBy { band -> band.value }.index shouldBe own
        bands[own].near(value = -6f, reach = 1.5f)
        bands[2] shouldBeLessThan QUIET
    }

    test("silence and a short block have a spectrum too") {
        val silence = analyzer.spectrum(block = AudioBlock(format, FloatArray(0)), bands = PIECES)
        silence.toList() shouldBe List(PIECES) { AudioAnalyzer.SILENCE }
        val short = FloatArray(200) { 1f }
        analyzer.spectrum(block = AudioBlock(format, short), bands = PIECES).size shouldBe PIECES
    }

    test("an analyzer refuses what makes no sense") {
        val block = AudioBlock(format, FloatArray(0))
        shouldThrow<IllegalArgumentException> { AudioAnalyzer(window = 1_000) }
        shouldThrow<IllegalArgumentException> { analyzer.spectrum(block = block, bands = 0) }
        shouldThrow<IllegalArgumentException> { analyzer.spectrum(block = block, bands = 1, lowest = 0f) }
    }

    test("a whole sound is drawn in as many pieces as asked for") {
        val samples = Waves.sine(SECOND).mapIndexed { index, sample -> sample.takeIf { index < SECOND } ?: 0f }
        val outline = outlineOf(samples = samples.toFloatArray(), pieces = PIECES)
        outline.length shouldBe 1.seconds
        outline.channels shouldHaveSize 2
        val left = outline.channels[0]
        val quiet = PEAK / 2
        left.highest.map { value -> value > quiet } shouldBe List(PIECES) { piece -> piece < PIECES / 2 }
        left.lowest[0].near(value = -PEAK, reach = 0.001f)
        left.mean[0].near(value = PEAK / sqrt(2f), reach = 0.01f)
        left.mean.last() shouldBe 0f
    }

    context("a sound is drawn in as many pieces as a long timeline needs") {
        withTests(fine) { pieces ->
            val frames = pieces * 2
            val outline = outlineOf(samples = Waves.sine(frames), pieces = pieces)
            val left = outline.channels[0]
            left.mean shouldHaveSize pieces
            left.highest.max().near(value = PEAK, reach = 0.001f)
            left.lowest.min().near(value = -PEAK, reach = 0.001f)
        }
    }

    test("more pieces than an outline can have are refused") {
        val most = 1 shl 20
        outlineOf(samples = Waves.sine(SECOND), pieces = most).channels[0].mean shouldHaveSize SECOND
        shouldThrow<IllegalArgumentException> { outlineOf(samples = FloatArray(0), pieces = most + 1) }
    }

    test("a short sound is drawn in fewer pieces, and an empty one in none") {
        val frames = 3
        outlineOf(samples = Waves.sine(frames), pieces = PIECES).channels[0].mean shouldHaveSize frames
        outlineOf(samples = FloatArray(0), pieces = PIECES).channels[0].mean shouldHaveSize 0
        shouldThrow<IllegalArgumentException> { outlineOf(samples = FloatArray(0), pieces = 0) }
    }
}) {
    private companion object {
        val fine: List<Int> = listOf(32_768, 46_341, 100_000)
        const val SECOND: Int = 8_000
        const val PEAK: Float = 0.5f
        const val QUIET: Float = -80f
        const val PIECES: Int = 10

        suspend fun outlineOf(samples: FloatArray, pieces: Int): SoundOutline {
            val outline = Waves.open(Waves.sourceOf(samples)).use { decoder -> decoder.outline(pieces) }
            return outline.getOrNull().shouldNotBeNull()
        }
    }
}
