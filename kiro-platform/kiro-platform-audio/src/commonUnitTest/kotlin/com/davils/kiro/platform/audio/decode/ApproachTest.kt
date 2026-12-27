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

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.decode.internal.system.Approach
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val LOW: Int = 16_000
private const val USUAL: Int = 48_000

private fun approach(frame: Long, rate: Int, length: Duration?, first: Duration = Duration.ZERO): Duration {
    val format = AudioFormat(sampleRate = rate, channels = 2)
    return Approach.of(frame = frame, format = format, first = first, length = length)
}

class ApproachTest : FunSpec({
    test("a place is approached from a little before it") {
        approach(frame = 2L * USUAL, rate = USUAL, length = 10.seconds) shouldBe 1_900.milliseconds
        approach(frame = 2L * USUAL, rate = USUAL, length = null) shouldBe 1_900.milliseconds
    }

    test("nothing lies before the start") {
        approach(frame = 0L, rate = USUAL, length = 10.seconds) shouldBe Duration.ZERO
        approach(frame = 1L, rate = USUAL, length = null) shouldBe Duration.ZERO
    }

    test("a long lead never asks for a place behind the end") {
        approach(frame = LOW + 2_112L, rate = LOW, length = 1.seconds) shouldBe 900.milliseconds
        approach(frame = 10L * USUAL + 81_600L, rate = USUAL, length = 10.seconds) shouldBe 9_900.milliseconds
    }

    test("a sound counts from the time of its first samples") {
        val early = approach(frame = 2L * USUAL, rate = USUAL, length = 10.seconds, first = (-500).milliseconds)
        val late = approach(frame = 2L * USUAL, rate = USUAL, length = 10.seconds, first = 500.milliseconds)
        early shouldBe 1_400.milliseconds
        late shouldBe 2_400.milliseconds
    }
})
