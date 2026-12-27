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
import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoSize
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration

internal class FilmFacts(
    val soundStart: Duration = Duration.ZERO,
    val length: Duration? = null,
    val size: VideoSize? = null,
    private val isInFragments: Boolean = false,
) {
    fun lengthOf(told: Duration?): Duration? = told.takeUnless { isInFragments } ?: length

    companion object {
        private val films: Map<MediaKind, suspend (FilmBytes) -> FilmFacts> = mapOf(
            MediaKind.Mp4 to { bytes -> Mp4Film(bytes).facts() },
            MediaKind.QuickTime to { bytes -> Mp4Film(bytes).facts() },
            MediaKind.Matroska to { bytes -> MatroskaFilm(bytes).facts() },
        )

        suspend fun of(reader: MediaReader, kind: MediaKind?): FilmFacts =
            films[kind]?.invoke(FilmBytes(reader)) ?: FilmFacts()

        fun sizeOf(width: Long, height: Long): VideoSize? {
            val sides = 1L..Limits.SIDE
            val isKnown = width in sides && height in sides
            if (!isKnown) return null
            return VideoSize(width = width.toInt(), height = height.toInt())
        }
    }
}
