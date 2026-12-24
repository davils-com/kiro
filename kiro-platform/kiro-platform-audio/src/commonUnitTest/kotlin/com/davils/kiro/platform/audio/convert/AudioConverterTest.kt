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

package com.davils.kiro.platform.audio.convert

import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.fixture.near
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kiro.platform.audio.tag.AudioTag
import com.davils.kiro.platform.audio.tag.AudioTags
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.collections.shouldContainInOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.math.abs

class AudioConverterTest : FunSpec({
    context("a sound keeps its samples in every depth") {
        withTests(SampleDepth.entries) { depth ->
            val samples = Waves.sine(FRAMES)
            val sink = MemorySink()
            val info = converted(source = Waves.sourceOf(samples), sink = sink, conversion = AudioConversion(depth))
            info.frames shouldBe FRAMES.toLong()
            info.bitDepth shouldBe depth.bits
            val decoded = Waves.decoded(mediaSourceOf(sink.toByteString()))
            decoded.info shouldBe info
            val step = 1f / (1L shl minOf(a = depth.bits - 1, b = 23))
            val pairs = decoded.samples.zip(samples)
            pairs.maxOf { [after, before] -> abs(after - before) }.near(value = 0f, reach = step)
        }
    }

    test("a sound gets another rate and other channels") {
        val rate = 11_025
        val target = AudioFormat(sampleRate = rate, channels = 1)
        val conversion = AudioConversion(SampleDepth.Float32, sampleRate = rate, channels = 1)
        val sink = MemorySink()
        val _ = converted(source = Waves.sourceOf(Waves.sine(8_000)), sink = sink, conversion = conversion)
        val [info, samples] = Waves.decoded(mediaSourceOf(sink.toByteString()))
        info.format shouldBe target
        info.frames shouldBe rate.toLong()
        val expected = Waves.sine(frames = rate, format = target)
        val inner = 500..<10_500
        inner.maxOf { index -> abs(samples[index] - expected[index]) }.near(value = 0f, reach = 0.0002f)
    }

    test("the texts a WAV can hold are kept") {
        val texts = mapOf(AudioTag.Title to "Größe", AudioTag.Artist to "Somebody", AudioTag.Track to "3")
        val tags = AudioTags(texts = texts + (AudioTag.Composer to "Nobody"))
        val bytes = Waves.bytesOf(samples = Waves.sine(1), tags = tags)
        Waves.decoded(mediaSourceOf(bytes)).info.tags shouldBe AudioTags(texts = texts)
    }

    test("the progress grows to the end") {
        val progress = mutableListOf<Float?>()
        val source = Waves.sourceOf(Waves.sine(10_000))
        val _ = AudioConverter().convert(source = source, target = MemorySink(), onProgress = progress::add)
        val steps = listOf(0.4096f, 0.8192f, 1f)
        progress shouldContainInOrder steps
    }

    test("a target that refuses is reported, and so is a sound nobody knows") {
        val converter = AudioConverter()
        val source = Waves.sourceOf(Waves.sine(10_000))
        val refused = converter.convert(source = source, target = MemorySink(limit = 1_000))
        refused.failureOrNull()?.reason shouldBe AudioFailureReason.Unwritable
        val broken = mediaSourceOf(Waves.bytesOf(FloatArray(0)).substring(1))
        val unknown = converter.convert(source = broken, target = MemorySink())
        unknown.failureOrNull()?.reason shouldBe AudioFailureReason.UnknownFormat
    }

    test("an empty sound becomes an empty WAV") {
        val [info, samples] = Waves.decoded(Waves.sourceOf(FloatArray(0)))
        info.container shouldBe AudioContainer.Wav
        info.frames shouldBe 0L
        samples.size shouldBe 0
    }
}) {
    private companion object {
        const val FRAMES: Int = 5_000

        suspend fun converted(source: MediaSource, sink: MemorySink, conversion: AudioConversion): AudioInfo {
            val outcome = AudioConverter().convert(source = source, target = sink, conversion = conversion)
            return outcome.getOrNull().shouldNotBeNull()
        }
    }
}
