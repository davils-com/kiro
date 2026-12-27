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

package com.davils.kiro.platform.video.decode.internal.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.video.VideoCodec
import com.davils.kiro.platform.video.VideoContainer
import com.davils.kiro.platform.video.VideoInfo
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.PictureTurn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.math.abs
import kotlin.math.roundToInt

@DavilsPlatformBinding
internal class MovieTrack(asset: MemorySegment, val track: MemorySegment, container: VideoContainer) {
    val turn: PictureTurn
    val info: VideoInfo

    init {
        val transform = Movies.structure(owner = track, name = "preferredTransform", words = TRANSFORM)
        turn = PictureTurn.of(
            List(AXES) { index -> transform.getAtIndex(ValueLayout.JAVA_DOUBLE, index.toLong()) },
        )
        val shape = Movies.structure(owner = track, name = "naturalSize", words = 2)
        val sides = List(2) { index -> abs(shape.getAtIndex(ValueLayout.JAVA_DOUBLE, index.toLong())).roundToInt() }
        val size = VideoSize(width = sides[0], height = sides[1])
        val length = Movies.structure(owner = asset, name = "duration", words = TIME)
        val rate = ObjectiveC.decimal(Movies.property(owner = track, name = "nominalFrameRate"), "doubleValue")
        info = VideoInfo(
            container = container,
            codec = codecs[codeOf()] ?: VideoCodec.Other,
            size = lying(size),
            frameRate = rate.takeIf { found -> found > 0.0 },
            length = Movies.timeAt(memory = length, offset = 0L),
        )
    }

    fun lying(size: VideoSize): VideoSize =
        VideoSize(width = size.height, height = size.width).takeIf { turn.isLying } ?: size

    private fun codeOf(): String? {
        val description = ObjectiveC.ask(ObjectiveC.ask(track, "formatDescriptions"), "firstObject")
        if (ObjectiveC.isNil(description)) return null
        val code = Foreign.integer(Movies.symbol("CMFormatDescriptionGetMediaSubType"), listOf(description))
        return CharArray(Int.SIZE_BYTES) { index -> (code ushr LETTER - index * Byte.SIZE_BITS and BYTE).toChar() }
            .concatToString()
    }

    private companion object {
        const val TRANSFORM: Int = 6
        const val AXES: Int = 4
        const val TIME: Int = 3
        const val LETTER: Int = 24
        const val BYTE: Int = 0xFF
        val codecs: Map<String, VideoCodec> = mapOf(
            "avc1" to VideoCodec.H264,
            "avc3" to VideoCodec.H264,
            "hvc1" to VideoCodec.H265,
            "hev1" to VideoCodec.H265,
            "av01" to VideoCodec.Av1,
            "vp08" to VideoCodec.Vp8,
            "vp09" to VideoCodec.Vp9,
            "mp4v" to VideoCodec.Mpeg4,
            "apco" to VideoCodec.ProRes,
            "apcs" to VideoCodec.ProRes,
            "apcn" to VideoCodec.ProRes,
            "apch" to VideoCodec.ProRes,
            "ap4h" to VideoCodec.ProRes,
            "ap4x" to VideoCodec.ProRes,
        )
    }
}
