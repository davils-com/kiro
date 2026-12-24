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

package com.davils.kiro.platform.video.play.internal

import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.platform.video.decode.internal.orThrow
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope

internal class StageOpener(
    private val decoders: VideoDecoders,
    private val track: SoundTrack,
    private val scope: CoroutineScope,
) {
    suspend fun open(source: MediaSource): Stage {
        val own = systemStageOf(source = source, decoders = decoders)
        return own ?: decoded(source = source, decoder = decoders.open(source).orThrow())
    }

    private fun decoded(source: MediaSource, decoder: VideoDecoder): Stage {
        val stage = isolated { stageOf(decoder = decoder, keeper = Timekeeper(track = track, source = source)) }
        return stage.onFailure { decoder.close() }.getOrThrow()
    }

    private fun stageOf(decoder: VideoDecoder, keeper: Timekeeper): Stage {
        val stage = isolated { DecodedStage(decoder = decoder, keeper = keeper, scope = scope) }
        return stage.onFailure { keeper.close() }.getOrThrow()
    }
}
