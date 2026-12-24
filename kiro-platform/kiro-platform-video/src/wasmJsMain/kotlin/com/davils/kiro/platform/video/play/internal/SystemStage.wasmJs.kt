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

import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.decode.VideoDecoders
import com.davils.kiro.platform.video.decode.internal.SystemFilm
import com.davils.kiro.platform.video.decode.internal.WebFilm
import com.davils.kiro.platform.video.decode.internal.headOf
import com.davils.kiro.platform.video.decode.internal.readable
import com.davils.kore.core.failure.isolated

internal actual suspend fun systemStageOf(source: MediaSource, decoders: VideoDecoders): Stage? {
    if (!decoders.isAskingSystem) return null
    val reader = readable(source::open)
    try {
        return stageOf(source = source, reader = reader, decoders = decoders)
    } finally {
        val _ = isolated { reader.close() }
    }
}

private suspend fun stageOf(source: MediaSource, reader: MediaReader, decoders: VideoDecoders): Stage? {
    val head = headOf(reader)
    if (decoders.isAdded(source = source, head = head)) return null
    return WebStage(WebFilm.open(SystemFilm.of(reader = reader, head = head)))
}
