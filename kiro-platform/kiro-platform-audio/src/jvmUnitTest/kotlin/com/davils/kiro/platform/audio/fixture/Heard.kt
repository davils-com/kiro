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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.decode.AudioDecoders
import com.davils.kiro.platform.audio.decode.internal.orThrow
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull

internal class Heard private constructor(val samples: List<Float>, val reason: AudioFailureReason?) {
    companion object {
        suspend fun of(file: ByteArray, isAskingSystem: Boolean = false): Heard {
            val decoders = AudioDecoders(isAskingSystem = isAskingSystem)
            val opened = decoders.open(Waves.sourceOf(file))
            return opened.orThrow().use { decoder -> of(decoder) }
        }

        private suspend fun of(decoder: AudioDecoder): Heard {
            val samples = mutableListOf<Float>()
            var read = decoder.read()
            var block = read.getOrNull()
            while (block != null) {
                samples += block.toFloatArray().asList()
                read = decoder.read()
                block = read.getOrNull()
            }
            return Heard(samples = samples, reason = read.failureOrNull()?.reason)
        }
    }
}
