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
import com.davils.kiro.platform.audio.signal.internal.ChannelMix
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe

class ChannelMixTest : FunSpec({
    test("one channel is heard on both sides, and both sides as one") {
        val both = mixed(from = 1, to = 2, samples = floatArrayOf(1f, -1f))
        both.toList() shouldContainExactly listOf(1f, 1f, -1f, -1f)
        mixed(from = 2, to = 1, samples = floatArrayOf(1f, 1f))[0].near(1f)
    }

    test("no mix is louder than its loudest channel") {
        for (from in 1..MOST) {
            for (to in 1..MOST) {
                val mixed = mixed(from = from, to = to, samples = FloatArray(from) { 1f })
                mixed.size shouldBe to
                mixed.max() shouldBeLessThanOrEqual LOUDEST
            }
        }
    }

    test("every speaker but the low one is heard in fewer channels") {
        for (from in 2..MOST) {
            for (to in 1..<from) {
                val silent = (0..<from).filter { channel ->
                    val samples = FloatArray(from) { index -> 1f.takeIf { index == channel } ?: 0f }
                    mixed(from = from, to = to, samples = samples).all { sample -> sample == 0f }
                }
                silent shouldBe listOf(LOW).filter { FIRST_WITH_LOW in to + 1..from }
            }
        }
    }
}) {
    private companion object {
        const val MOST: Int = 8
        const val LOW: Int = 3
        const val FIRST_WITH_LOW: Int = 6
        const val LOUDEST: Float = 1.0001f

        fun mixed(from: Int, to: Int, samples: FloatArray): FloatArray {
            val mix = ChannelMix(from = from, to = to)
            return mix.process(samples)
        }
    }
}
