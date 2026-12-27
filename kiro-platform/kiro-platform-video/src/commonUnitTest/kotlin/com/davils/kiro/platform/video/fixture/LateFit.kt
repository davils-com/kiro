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

package com.davils.kiro.platform.video.fixture

import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kore.core.outcome.Outcome

internal class LateFit(private val decoder: FakeDecoder) : VideoDecoder by decoder {
    private var wanted: VideoSize? = null

    override suspend fun fit(bounds: VideoSize): Outcome<Unit, VideoFailure> {
        wanted = bounds
        return Outcome.Success(Unit)
    }

    override suspend fun read(): Outcome<VideoFrame?, VideoFailure> {
        val frame = decoder.read()
        wanted?.let { bounds -> decoder.fit(bounds) }
        return frame
    }
}
