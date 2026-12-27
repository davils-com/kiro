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

package com.davils.kiro.platform.video.decode.internal.windows

import com.davils.kiro.platform.foreign.windows.MediaShape
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.math.roundToInt
import kotlin.time.Duration

internal class FoundationFormat(
    shape: MediaShape,
    length: Duration?,
    container: VideoContainer,
    shown: VideoSize? = null,
) {
    val degrees: Int = shape.degrees

    val turns: Int = degrees.mod(CIRCLE) / QUARTER

    val info: VideoInfo

    init {
        val pixel = shape.run { fractionOf(over = across, under = down) } ?: 1.0
        val whole = VideoSize(width = shape.width, height = shape.height)
        val seen = shown?.takeIf { size -> isPadded(whole = whole, shown = size) } ?: whole
        val stored = seen.copy(width = (seen.width * pixel).roundToInt())
        info = VideoInfo(
            container = container,
            codec = codecs[lettersOf(shape.codec)] ?: VideoCodec.Other,
            size = lying(stored),
            frameRate = shape.run { fractionOf(over = frames, under = seconds) }.takeUnless { container in unsure },
            length = length,
        )
    }

    fun lying(size: VideoSize): VideoSize {
        val isLying = turns % 2 == 1
        return VideoSize(width = size.height, height = size.width).takeIf { isLying } ?: size
    }

    private fun isPadded(whole: VideoSize, shown: VideoSize): Boolean {
        val padding = 0..<BLOCK
        return whole.width - shown.width in padding && whole.height - shown.height in padding
    }

    private fun fractionOf(over: Int, under: Int): Double? {
        val isKnown = over > 0 && under > 0
        return (over.toDouble() / under).takeIf { isKnown }
    }

    private fun lettersOf(code: Int): String =
        CharArray(Int.SIZE_BYTES) { index -> (code ushr index * Byte.SIZE_BITS and BYTE).toChar() }.concatToString()

    private companion object {
        const val QUARTER: Int = 90
        const val CIRCLE: Int = 360
        const val BYTE: Int = 0xFF
        const val BLOCK: Int = 64
        val unsure: Set<VideoContainer> = setOf(VideoContainer.Matroska)
        val codecs: Map<String, VideoCodec> = mapOf(
            "H264" to VideoCodec.H264,
            "avc1" to VideoCodec.H264,
            "HEVC" to VideoCodec.H265,
            "HEVS" to VideoCodec.H265,
            "AV01" to VideoCodec.Av1,
            "VP80" to VideoCodec.Vp8,
            "VP90" to VideoCodec.Vp9,
            "MP4V" to VideoCodec.Mpeg4,
            "theo" to VideoCodec.Theora,
        )
    }
}
