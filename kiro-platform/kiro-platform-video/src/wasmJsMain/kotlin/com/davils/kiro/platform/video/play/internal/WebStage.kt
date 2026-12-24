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

import com.davils.kiro.platform.audio.play.SoundSettings
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.CheckedDecoder
import com.davils.kiro.platform.video.decode.internal.WebFilm
import com.davils.kiro.platform.video.frame.VideoFrame
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

internal class WebStage(private val film: WebFilm) : Stage {
    private var isWanted = false

    override val info: VideoInfo get() = film.info
    override val progress: StageProgress
        get() = StageProgress(
            position = film.position,
            buffered = info.length ?: film.position,
            dropped = film.dropped,
        )

    override val phase: StagePhase
        get() = StagePhase.Over.takeIf { film.isOver }
            ?: StagePhase.Resting.takeIf { !isWanted && !film.isFresh }
            ?: StagePhase.Running.takeIf { isWanted && film.isMoving }
            ?: StagePhase.Waiting

    override suspend fun turn(): VideoFrame? {
        film.check()
        if (film.isFresh) return film.picture()
        delay(WAIT)
        return null
    }

    override suspend fun play() {
        isWanted = true
        film.play()
    }

    override suspend fun pause() {
        isWanted = false
        film.pause()
    }

    override suspend fun seek(position: Duration) {
        film.seek(position.coerceIn(minimumValue = Duration.ZERO, maximumValue = info.length ?: Duration.INFINITE))
    }

    override suspend fun fit(bounds: VideoSize) {
        val wanted = info.size.within(bounds).within(CheckedDecoder.LARGEST)
        if (wanted != film.size) film.size = wanted
    }

    override suspend fun adjust(settings: SoundSettings) {
        film.adjust(settings)
    }

    override suspend fun close() {
        film.close()
    }

    private companion object {
        val WAIT: Duration = 8.milliseconds
    }
}
