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

import com.davils.kiro.platform.audio.decode.internal.mpeg.JointStereo
import com.davils.kiro.platform.audio.decode.internal.mpeg.MpegHead
import com.davils.kiro.platform.audio.decode.internal.mpeg.ScaleFactors
import com.davils.kiro.platform.audio.decode.internal.mpeg.Slot
import com.davils.kiro.platform.audio.fixture.near
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.math.sqrt

class JointStereoTest : FunSpec({
    test("a place spreads the sound of the left channel over both") {
        val [left, right] = spread(head = FULL, place = MIDDLE)
        left[0].near(HALF)
        right[0].near(HALF)
        val [hardLeft, silent] = spread(head = FULL, place = 6)
        hardLeft[0] shouldBe 1f
        silent[0] shouldBe 0f
        val [quiet, loud] = spread(head = FULL, place = 0)
        quiet[0] shouldBe 0f
        loud[0] shouldBe 1f
    }

    test("the lower rates weaken one side by the place") {
        val [odd, full] = spread(head = LOW, place = MIDDLE)
        odd[0].near(sqrt(HALF))
        full[0] shouldBe 1f
        val [whole, even] = spread(head = LOW, place = 2, scaleCode = 1)
        whole[0] shouldBe 1f
        even[0].near(sqrt(HALF))
    }

    test("the place that means nothing leaves the sound alone") {
        val [left, right] = spread(head = FULL, place = NOTHING)
        left[0] shouldBe 1f
        right[0] shouldBe 0f
    }

    test("a band below the last sound of the right channel is not spread") {
        val left = FloatArray(LINES) { 1f }
        val right = floatArrayOf(0f, 0f, 1f, 0f, 0f, 0f)
        val stereo = JointStereo(left = left, right = right, head = headOf(FULL))
        stereo.apply(slots = slots, factors = factorsOf(MIDDLE), scaleCode = 0)
        left[0] shouldBe 1f
        right[0] shouldBe 0f
        right.last().near(HALF)
    }

    test("each window of a short granule is spread on its own") {
        val left = FloatArray(LINES) { 1f }
        val right = FloatArray(LINES) { index -> 1f.takeIf { index == 1 } ?: 0f }
        val short = List(LINES) { index -> Slot(start = index, size = 1, target = index, step = 3, window = index % 3) }
        val stereo = JointStereo(left = left, right = right, head = headOf(FULL))
        stereo.apply(slots = short, factors = factorsOf(MIDDLE), scaleCode = 0)
        right[0].near(HALF)
        right[1] shouldBe 1f
        right[MIDDLE + 1].near(HALF)
    }
}) {
    private companion object {
        const val HALF: Float = 0.5f
        const val FULL: Int = 0xFB
        const val LOW: Int = 0xF3
        const val LINES: Int = 6
        const val MIDDLE: Int = 3
        const val NOTHING: Int = 7
        val slots: List<Slot> = List(MIDDLE) { index ->
            Slot(start = index * 2, size = 2, target = index * 2, step = 1, window = -1)
        }

        fun headOf(second: Int): MpegHead {
            val bytes = byteArrayOf(-1, second.toByte(), 0x90.toByte(), 0x50)
            return MpegHead.of(bytes = bytes, start = 0).shouldNotBeNull()
        }

        fun factorsOf(place: Int): ScaleFactors {
            val factors = ScaleFactors()
            factors.values.fill(place)
            factors.highest.fill(NOTHING)
            return factors
        }

        fun spread(head: Int, place: Int, scaleCode: Int = 0): Pair<FloatArray, FloatArray> {
            val left = FloatArray(LINES) { 1f }
            val right = FloatArray(LINES)
            val stereo = JointStereo(left = left, right = right, head = headOf(head))
            stereo.apply(slots = slots, factors = factorsOf(place), scaleCode = scaleCode)
            return left to right
        }
    }
}
