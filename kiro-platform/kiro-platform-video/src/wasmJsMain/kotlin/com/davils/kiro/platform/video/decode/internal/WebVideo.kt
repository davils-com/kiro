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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.frame.VideoFrame
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class WebVideo(private val film: WebFilm) : RawVideo {
    private var place = Duration.ZERO
    private var isOver = false

    override val info: VideoInfo get() = film.info

    override suspend fun next(): VideoFrame? {
        if (!isOver) film.seek(place)
        isOver = isOver || place - film.position > STEP
        if (isOver) return null
        val picture = film.picture()
        place += STEP
        isOver = info.length?.let { length -> place >= length } ?: film.isOver
        return picture
    }

    override suspend fun seek(position: Duration) {
        place = position
        isOver = false
    }

    override suspend fun fit(size: VideoSize) {
        film.size = size
    }

    override fun close() {
        film.close()
    }

    private companion object {
        val STEP: Duration = 1.seconds / 30
    }
}
