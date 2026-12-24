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

package com.davils.kiro.platform.audio

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LOUDEST: Float = (1L shl 31).toFloat()

class AudioBlockTest : FunSpec({
    test("a block passes on no sample that would ruin a calculation") {
        val format = AudioFormat(sampleRate = 8_000, channels = 1)
        val samples = floatArrayOf(0.5f, Float.NaN, Float.POSITIVE_INFINITY, -Float.MAX_VALUE, 3f)
        val tame = listOf(0.5f, 0f, 0f, -LOUDEST, 3f)
        val block = AudioBlock(format = format, samples = samples)
        block.toFloatArray().toList() shouldBe tame
    }

    test("a frame is whole") {
        val format = AudioFormat(sampleRate = 8_000, channels = 2)
        shouldThrow<IllegalArgumentException> { AudioBlock(format = format, samples = FloatArray(format.channels + 1)) }
        val block = AudioBlock(format = format, samples = floatArrayOf(0f, 1f, 2f, 3f))
        block.frames shouldBe 2
        block[1, 0] shouldBe 2f
    }
})
