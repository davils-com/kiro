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

package com.davils.kiro.ui.media.fixture

import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.VideoDecoder
import com.davils.kiro.platform.video.decode.VideoDecoderFactory
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class ColorFilm(length: Duration = 60.seconds, private val isBroken: Boolean = false) : VideoDecoderFactory {
    var size: VideoSize = VideoSize(width = 64, height = 32)

    val info: VideoInfo = VideoInfo(
        container = VideoContainer.Mp4,
        codec = VideoCodec.H264,
        size = size,
        length = length,
    )

    override suspend fun open(source: MediaSource, head: ByteString): VideoDecoder? {
        val decoder = ColorDecoder(this)
        return decoder.takeUnless { isBroken }
    }
}
