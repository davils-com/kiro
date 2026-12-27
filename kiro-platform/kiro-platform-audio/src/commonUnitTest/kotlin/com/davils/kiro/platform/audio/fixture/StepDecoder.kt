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

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.AudioInfo
import com.davils.kiro.platform.audio.decode.internal.RawDecoder

internal class StepDecoder(override val lead: Long, frames: Long? = null) : RawDecoder {
    private var place = 0L

    override val info: AudioInfo = AudioInfo(
        container = AudioContainer.Other,
        codec = AudioCodec.Other,
        format = Waves.format.copy(channels = 1),
        frames = frames,
    )

    override suspend fun next(): FloatArray? {
        val start = place
        place += STEP
        return FloatArray(STEP) { index -> (start + index).toFloat() }.takeIf { start < LENGTH }
    }

    override suspend fun seek(frame: Long): Long {
        place = minOf(a = frame, b = LENGTH) / STEP * STEP
        return place
    }

    companion object {
        const val LENGTH: Long = 8_192L
        private const val STEP: Int = 1_024
    }
}
