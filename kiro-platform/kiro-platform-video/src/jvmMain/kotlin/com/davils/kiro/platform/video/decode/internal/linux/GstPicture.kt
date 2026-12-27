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

package com.davils.kiro.platform.video.decode.internal.linux

import com.davils.kiro.platform.foreign.linux.GStreamer
import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.decode.internal.NativePicture
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.frame.internal.FramePool
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.nanoseconds

@DavilsPlatformBinding
internal object GstPicture {
    private const val FRACTION: String = "gst_structure_get_fraction"
    private const val TIME: Int = 3
    private const val TIME_PLACE: Long = 72L
    private const val READ: Int = 1
    private const val MAP_SIZE: Long = 104L
    private const val DATA_PLACE: Long = 16L
    private const val SIZE_PLACE: Long = 24L

    fun sizeOf(caps: MemorySegment): VideoSize {
        val [width, height] = sidesOf(caps)
        val [across, down] = numbersOf(caps = caps, function = FRACTION, name = "pixel-aspect-ratio")
        val pixel = (across.toDouble() / down).takeIf { across > 0 && down > 0 } ?: 1.0
        return VideoSize(width = (width * pixel).roundToInt(), height = height)
    }

    private fun sidesOf(caps: MemorySegment): List<Int> = listOf("width", "height").map { name ->
        numbersOf(caps = caps, function = "gst_structure_get_int", name = name).first()
    }

    fun rateOf(sample: MemorySegment): Double? {
        val [count, seconds] = numbersOf(caps = capsOf(sample), function = FRACTION, name = "framerate")
        return (count.toDouble() / seconds).takeIf { count > 0 && seconds > 0 }
    }

    fun frameOf(sample: MemorySegment, pool: FramePool): VideoFrame {
        val [width, height] = sidesOf(capsOf(sample))
        val size = VideoSize(width = width, height = height)
        val buffer = GStreamer.pointer("gst_sample_get_buffer", sample)
        val shown = buffer.reinterpret(TIME_PLACE + Long.SIZE_BYTES).get(ValueLayout.JAVA_LONG, TIME_PLACE)
        val segment = GStreamer.pointer("gst_sample_get_segment", sample)
        val time = GStreamer.long("gst_segment_to_stream_time", segment, TIME, shown).coerceAtLeast(0L)
        return Arena.ofConfined().use { arena ->
            val map = arena.allocate(MAP_SIZE, Long.SIZE_BYTES.toLong())
            check(GStreamer.integer("gst_buffer_map", buffer, map, READ) != 0) { "The picture cannot be read" }
            try {
                pictureOf(map = map, size = size).frame(time = time.nanoseconds, pool = pool)
            } finally {
                GStreamer.run("gst_buffer_unmap", buffer, map)
            }
        }
    }

    private fun pictureOf(map: MemorySegment, size: VideoSize): NativePicture {
        val length = map.get(ValueLayout.JAVA_LONG, SIZE_PLACE)
        return NativePicture(
            memory = map.get(ValueLayout.ADDRESS, DATA_PLACE).reinterpret(length),
            stride = size.width.toLong() * Limits.PIXEL,
            size = size,
        )
    }

    private fun capsOf(sample: MemorySegment): MemorySegment = GStreamer.pointer("gst_sample_get_caps", sample)

    private fun numbersOf(caps: MemorySegment, function: String, name: String): List<Int> =
        Arena.ofConfined().use { arena ->
            val structure = GStreamer.pointer("gst_caps_get_structure", caps, 0)
            val found = List(2) { arena.allocate(ValueLayout.JAVA_INT) }
            val _ = GStreamer.integer(function, structure, arena.allocateFrom(name), found[0], found[1])
            found.map { number -> number.get(ValueLayout.JAVA_INT, 0L) }
        }
}
