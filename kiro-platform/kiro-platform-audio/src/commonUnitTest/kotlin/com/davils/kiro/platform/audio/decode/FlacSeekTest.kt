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

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.decode.internal.orThrow
import com.davils.kiro.platform.audio.fixture.Dice
import com.davils.kiro.platform.audio.fixture.TinyFlac
import com.davils.kiro.platform.audio.fixture.Waves
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.shouldBe

private const val BLOCK: Int = 4_096
private const val BLOCKS: Int = 65
private const val MIDDLE: Int = 32
private const val PLACE: Int = 2_100
private const val INSIDE: Int = 1_000
private const val LOUDEST: Int = 100

private fun quiet(): List<ByteArray> {
    val dice = Dice(11)
    return List(BLOCKS) { ByteArray(BLOCK) { dice.next(LOUDEST).toByte() } }
}

private val lookalikes: Map<String, ByteArray> = mapOf(
    "of the same shape" to TinyFlac.head(number = 0, blockSize = BLOCK, channels = 1),
    "with other channels" to TinyFlac.head(number = 0, blockSize = BLOCK, channels = 2),
)

private fun samplesOf(block: AudioBlock?): List<Float> = block?.run { toFloatArray().toList() }.orEmpty()

class FlacSeekTest : FunSpec({
    context("samples that look like the head of a frame do not mislead a seek") {
        withTests(nameFn = { [name, _] -> name }, lookalikes.toList()) { [_, head] ->
            val blocks = quiet()
            head.copyInto(destination = blocks[MIDDLE], destinationOffset = PLACE)
            val file = TinyFlac.spoken(blocks)
            val whole = Waves.samplesOf(file)
            whole.size shouldBe BLOCK * BLOCKS
            Waves.open(Waves.sourceOf(file)).use { decoder ->
                repeat(BLOCKS) { block ->
                    val start = block * BLOCK + INSIDE
                    decoder.seek(start.toLong()).orThrow()
                    val samples = samplesOf(decoder.read().orThrow())
                    samples shouldBe whole.subList(fromIndex = start, toIndex = start + samples.size)
                    samples.isEmpty() shouldBe false
                }
            }
        }
    }
})
