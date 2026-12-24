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

import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.RawVideo
import com.davils.kiro.platform.video.frame.VideoFrame
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class FakeVideo(size: VideoSize, private val isBroken: Boolean = false) : RawVideo {
    val calls: MutableList<String> = mutableListOf()

    override val info: VideoInfo = VideoInfo(
        container = VideoContainer.Mp4,
        codec = VideoCodec.Vp9,
        size = size,
        length = 3.seconds,
    )

    override suspend fun next(): VideoFrame? {
        check(!isBroken) { "Broken" }
        return null
    }

    override suspend fun seek(position: Duration) {
        calls += "seek $position"
    }

    override suspend fun fit(size: VideoSize) {
        calls += "fit ${size.width}x${size.height}"
    }

    override fun close() {
        calls += "close"
        error("It does not want to")
    }
}
