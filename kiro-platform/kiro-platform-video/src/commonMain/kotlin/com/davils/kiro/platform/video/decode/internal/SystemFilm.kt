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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.audio.source.MediaKind
import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.io.bytestring.ByteString

internal class SystemFilm private constructor(
    val reader: MediaReader,
    val size: Long,
    val kind: MediaKind,
    val container: VideoContainer,
    val facts: FilmFacts,
) {
    companion object {
        private val containers: Map<MediaKind, VideoContainer> = mapOf(
            MediaKind.QuickTime to VideoContainer.QuickTime,
            MediaKind.Mp4 to VideoContainer.Mp4,
            MediaKind.Matroska to VideoContainer.Matroska,
            MediaKind.Ogg to VideoContainer.Ogg,
            MediaKind.Avi to VideoContainer.Avi,
            MediaKind.WindowsMedia to VideoContainer.Other,
            MediaKind.Flash to VideoContainer.Other,
            MediaKind.ProgramStream to VideoContainer.Other,
            MediaKind.TransportStream to VideoContainer.Other,
        )

        suspend fun of(reader: MediaReader, head: ByteString): SystemFilm {
            val size = reader.size ?: throw VideoException(VideoFailureReason.Unsupported)
            val kind = MediaKind.of(head)
            val container = containers[kind]
            if (kind == null || container == null) throw VideoException(VideoFailureReason.UnknownFormat)
            return SystemFilm(
                reader = reader,
                size = size,
                kind = kind,
                container = container,
                facts = FilmFacts.of(reader = reader, kind = kind),
            )
        }
    }
}
