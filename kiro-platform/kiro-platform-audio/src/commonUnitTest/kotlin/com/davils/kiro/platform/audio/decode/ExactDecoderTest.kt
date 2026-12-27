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

import com.davils.kiro.platform.audio.decode.internal.ExactDecoder
import com.davils.kiro.platform.audio.fixture.StepDecoder
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LEAD: Long = 2_112L
private const val COUNT: Long = 3_000L

private suspend fun decoder(frames: Long? = null): ExactDecoder =
    ExactDecoder(raw = StepDecoder(lead = LEAD, frames = frames), reader = Waves.sourceOf(ByteArray(0)).open())

private suspend fun ExactDecoder.rest(): List<Long> {
    val places = mutableListOf<Long>()
    var block = read().getOrNull()
    while (block != null) {
        places += block.samples.map(Float::toLong)
        block = read().getOrNull()
    }
    return places
}

class ExactDecoderTest : FunSpec({
    test("a sound begins right behind what its encoder added, even when nobody knows its length") {
        decoder().use { sound -> sound.rest() shouldBe (LEAD..<StepDecoder.LENGTH).toList() }
        decoder(frames = COUNT).use { sound -> sound.rest() shouldBe (LEAD..<LEAD + COUNT).toList() }
    }

    test("a jump counts from there too") {
        decoder().use { sound ->
            sound.seek(COUNT) shouldBe Outcome.Success(Unit)
            sound.rest() shouldBe (LEAD + COUNT..<StepDecoder.LENGTH).toList()
            sound.seek(0L) shouldBe Outcome.Success(Unit)
            sound.rest() shouldBe (LEAD..<StepDecoder.LENGTH).toList()
        }
    }

    test("a jump behind everything is the end") {
        listOf(null, COUNT).forEach { frames ->
            decoder(frames = frames).use { sound ->
                sound.seek(Long.MAX_VALUE) shouldBe Outcome.Success(Unit)
                sound.read() shouldBe Outcome.Success(null)
            }
        }
    }
})
