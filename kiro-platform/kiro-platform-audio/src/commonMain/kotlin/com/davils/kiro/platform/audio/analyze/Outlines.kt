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

import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.analyze.internal.OutlineBuilder
import com.davils.kiro.platform.audio.decode.AudioDecoder
import com.davils.kiro.platform.audio.decode.internal.Breath
import com.davils.kiro.platform.audio.decode.internal.guarded
import com.davils.kiro.platform.audio.decode.internal.orThrow
import com.davils.kore.core.outcome.Outcome

/**
 * Reads this sound from where it is to its end and draws its shape.
 *
 * @param pieces the number of pieces to cut the sound into. A sound with fewer frames gives fewer.
 * @return the shape, or why the sound cannot be read.
 * @throws IllegalArgumentException if [pieces] is not positive or more than 1,048,576.
 * @since 1.0.0
 */
public suspend fun AudioDecoder.outline(pieces: Int): Outcome<SoundOutline, AudioFailure> {
    require(pieces in 1..Limits.PIECES) { "An outline has between 1 and ${Limits.PIECES} pieces, not $pieces" }
    return guarded {
        val builder = OutlineBuilder(format = info.format, pieces = pieces)
        val breath = Breath()
        var block = read().orThrow()
        while (block != null) {
            breath.take()
            builder.add(block)
            block = read().orThrow()
        }
        builder.build()
    }
}
