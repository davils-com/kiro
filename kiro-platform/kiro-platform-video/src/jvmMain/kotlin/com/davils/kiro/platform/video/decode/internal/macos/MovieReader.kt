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
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.NativePicture
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.frame.internal.FramePool
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import kotlin.time.Duration

@DavilsPlatformBinding
internal class MovieReader(
    asset: MemorySegment,
    private val movie: MovieTrack,
    private val pool: FramePool,
    start: Duration,
    size: VideoSize,
) {
    private val reader: MemorySegment
    private val output: MemorySegment

    var isOver: Boolean = false
        private set

    init {
        val [made, taken] = ObjectiveC.pooled {
            val reader = ObjectiveC.ask(Movies.type("AVAssetReader"), CREATE, asset, MemorySegment.NULL)
            check(!ObjectiveC.isNil(reader)) { "AVFoundation cannot read the video" }
            val output = outputOf(movie.lying(size))
            ObjectiveC.tell(output, "setAlwaysCopiesSampleData:", 0.toByte())
            Movies.begin(reader = reader, position = start)
            check(ObjectiveC.flag(reader, "canAddOutput:", output)) { "AVFoundation cannot decode the video" }
            ObjectiveC.tell(reader, "addOutput:", output)
            val _ = ObjectiveC.flag(reader, "startReading")
            ObjectiveC.ask(reader, RETAIN) to ObjectiveC.ask(output, RETAIN)
        }
        reader = made
        output = taken
    }

    private fun outputOf(size: VideoSize): MemorySegment {
        val settings = ObjectiveC.ask(Movies.type("NSMutableDictionary"), "dictionary")
        val values = mapOf(
            "kCVPixelBufferPixelFormatTypeKey" to BGRA,
            "kCVPixelBufferWidthKey" to size.width.toLong(),
            "kCVPixelBufferHeightKey" to size.height.toLong(),
        )
        values.forEach { [key, value] ->
            ObjectiveC.tell(settings, "setObject:forKey:", Movies.number(value), Movies.pictureKey(key))
        }
        val type = Movies.type("AVAssetReaderTrackOutput")
        return ObjectiveC.ask(type, "assetReaderTrackOutputWithTrack:outputSettings:", movie.track, settings)
    }

    fun take(): VideoFrame? {
        val sample = ObjectiveC.pooled { ObjectiveC.ask(output, "copyNextSampleBuffer") }
        isOver = ObjectiveC.isNil(sample)
        check(!isOver || ObjectiveC.number(reader, "status") != FAILED) { "AVFoundation failed while it decoded" }
        if (isOver) return null
        try {
            return frameOf(sample)
        } finally {
            ObjectiveC.release(sample)
        }
    }

    private fun frameOf(sample: MemorySegment): VideoFrame? {
        val image = Foreign.pointer(Movies.symbol("CMSampleBufferGetImageBuffer"), listOf(sample))
        val time = timeOf(sample)
        if (ObjectiveC.isNil(image) || time == null) return null
        val status = Foreign.integer(Movies.symbol("CVPixelBufferLockBaseAddress"), listOf(image, READ_ONLY))
        check(status == 0) { "The picture cannot be read" }
        try {
            return pictureOf(image).frame(time = time, pool = pool)
        } finally {
            val _ = Foreign.integer(Movies.symbol("CVPixelBufferUnlockBaseAddress"), listOf(image, READ_ONLY))
        }
    }

    private fun timeOf(sample: MemorySegment): Duration? = Arena.ofConfined().use { arena ->
        val timing = arena.allocate(TIMING, Long.SIZE_BYTES.toLong())
        val status = Foreign.integer(
            function = Movies.symbol("CMSampleBufferGetSampleTimingInfo"),
            arguments = listOf(sample, 0L, timing),
        )
        Movies.timeAt(memory = timing, offset = SHOWN).takeIf { status == 0 }
    }

    private fun pictureOf(image: MemorySegment): NativePicture {
        val [stride, width, height] = listOf("BytesPerRow", "Width", "Height").map { name ->
            Foreign.long(Movies.symbol("CVPixelBufferGet$name"), listOf(image))
        }
        val memory = Foreign.pointer(Movies.symbol("CVPixelBufferGetBaseAddress"), listOf(image))
        return NativePicture(
            memory = memory.reinterpret(stride * height),
            stride = stride,
            size = VideoSize(width = width.toInt(), height = height.toInt()),
            turns = movie.turns,
        )
    }

    fun close() {
        ObjectiveC.pooled {
            releaseAll(
                { ObjectiveC.tell(reader, "cancelReading") },
                { ObjectiveC.release(output) },
                { ObjectiveC.release(reader) },
            )
        }
    }

    private companion object {
        const val CREATE: String = "assetReaderWithAsset:error:"
        const val RETAIN: String = "retain"
        const val BGRA: Long = 0x42475241
        const val FAILED: Long = 3
        const val READ_ONLY: Long = 1
        const val TIMING: Long = 72
        const val SHOWN: Long = 24
    }
}
