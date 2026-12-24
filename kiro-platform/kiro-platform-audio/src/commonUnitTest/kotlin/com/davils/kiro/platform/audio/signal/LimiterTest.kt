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

import com.davils.kiro.platform.audio.fixture.near
import com.davils.kiro.platform.audio.signal.internal.Limiter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe

class LimiterTest : FunSpec({
    test("what is too loud becomes as loud as the format allows, and what follows recovers") {
        val limiter = Limiter(channels = 2, sampleRate = 1_000)
        val samples = floatArrayOf(4f, 1f) + FloatArray(2_000) { 0.5f }
        val first = listOf(1f, 0.25f)
        limiter.process(samples)
        samples.take(first.size) shouldBe first
        samples[first.size] shouldBeLessThan first.last()
        samples.last().near(value = 0.5f)
    }

    test("a sample that is no number becomes silence and changes nothing after it") {
        val limiter = Limiter(channels = 1, sampleRate = 1_000)
        val samples = floatArrayOf(0.5f, Float.NaN, 0.5f, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0.5f)
        val tame = listOf(0.5f, 0f, 0.5f, 0f, 0f, 0.5f)
        limiter.process(samples)
        samples.toList() shouldBe tame
    }

    test("a new sound is not softened by the last one") {
        val limiter = Limiter(channels = 1, sampleRate = 1_000)
        val loud = floatArrayOf(1_000f)
        limiter.process(loud)
        limiter.reset()
        val samples = floatArrayOf(0.5f)
        val before = samples.toList()
        limiter.process(samples)
        samples.toList() shouldBe before
    }
})
