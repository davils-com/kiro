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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.video.play.internal

import com.davils.kiro.platform.audio.source.MediaKind
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.platform.video.decode.internal.FilmFacts
import com.davils.kiro.platform.video.decode.internal.guarded
import com.davils.kiro.platform.video.decode.internal.headOf
import com.davils.kiro.platform.video.decode.internal.orThrow
import com.davils.kiro.platform.video.decode.internal.readable
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Duration

internal class StageOpener(
    private val decoders: VideoDecoders,
    private val track: SoundTrack,
    private val scope: CoroutineScope,
) {
    suspend fun open(source: MediaSource): Stage {
        val own = systemStageOf(source = source, decoders = decoders)
        return own ?: decoded(source = source, decoder = decoders.open(source).orThrow())
    }

    private suspend fun decoded(source: MediaSource, decoder: VideoDecoder): Stage = keeping(decoder::close) {
        val keeper = Timekeeper(track = track.beginningAt(startOf(source)), source = source)
        keeping(keeper::close) { DecodedStage(decoder = decoder, keeper = keeper, scope = scope) }
    }

    private suspend fun startOf(source: MediaSource): Duration {
        val facts = guarded {
            readable(source::open).use { reader ->
                FilmFacts.of(reader = reader, kind = MediaKind.of(headOf(reader)))
            }
        }
        return facts.getOrNull()?.soundStart ?: Duration.ZERO
    }

    private inline fun keeping(noinline close: () -> Unit, block: () -> Stage): Stage {
        var stage: Stage? = null
        try {
            val made = block()
            stage = made
            return made
        } finally {
            if (stage == null) isolated(close)
        }
    }
}
