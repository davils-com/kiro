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

import com.davils.kiro.platform.foreign.windows.ComObject
import com.davils.kiro.platform.foreign.windows.MediaFoundation
import com.davils.kiro.platform.foreign.windows.MediaFoundationReader
import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlin.math.roundToInt

@DavilsPlatformBinding
internal class FoundationFormat(type: ComObject, reader: MediaFoundationReader, container: VideoContainer) {
    private val degrees = isolated { MediaFoundation.number(owner = type, key = FoundationKeys.TURN) }.getOrDefault(0)

    val turns: Int = degrees.mod(CIRCLE) / QUARTER

    val info: VideoInfo

    init {
        val [width, height] = MediaFoundation.pair(owner = type, key = FoundationKeys.SIZE)
        val shape = fractionOf(type = type, key = FoundationKeys.SHAPE)
        val [across, down] = shape ?: Pair(first = 1, second = 1)
        val letters = lettersOf(MediaFoundation.code(owner = type, key = FoundationKeys.MINOR))
        val rate = fractionOf(type = type, key = FoundationKeys.RATE)
        info = VideoInfo(
            container = container,
            codec = codecs[letters] ?: VideoCodec.Other,
            size = lying(VideoSize(width = (width.toDouble() * across / down).roundToInt(), height = height)),
            frameRate = rate?.let { [frames, seconds] -> frames.toDouble() / seconds },
            length = reader.length(),
        )
    }

    private fun fractionOf(type: ComObject, key: String): Pair<Int, Int>? {
        val found = isolated { MediaFoundation.pair(owner = type, key = key) }.getOrNull()
        return found?.takeIf { [first, second] -> first > 0 && second > 0 }
    }

    private fun lettersOf(code: Int): String =
        CharArray(Int.SIZE_BYTES) { index -> (code ushr index * Byte.SIZE_BITS and BYTE).toChar() }.concatToString()

    fun lying(size: VideoSize): VideoSize {
        val isLying = turns % 2 == 1
        return VideoSize(width = size.height, height = size.width).takeIf { isLying } ?: size
    }

    fun wanted(size: VideoSize): Map<String, Any> {
        val raw = lying(size)
        return mapOf(
            FoundationKeys.MAJOR to FoundationKeys.VIDEO,
            FoundationKeys.MINOR to FoundationKeys.RGB,
            FoundationKeys.SIZE to both(first = raw.width, second = raw.height),
            FoundationKeys.STRIDE to raw.width * Limits.PIXEL,
            FoundationKeys.SHAPE to both(first = 1, second = 1),
            FoundationKeys.TURN to degrees,
        )
    }

    private fun both(first: Int, second: Int): Long = first.toLong() shl Int.SIZE_BITS or second.toLong()

    private companion object {
        const val QUARTER: Int = 90
        const val CIRCLE: Int = 360
        const val BYTE: Int = 0xFF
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
