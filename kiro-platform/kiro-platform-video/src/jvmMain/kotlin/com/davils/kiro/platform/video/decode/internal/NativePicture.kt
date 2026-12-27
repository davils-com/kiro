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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoSize
import com.davils.kiro.platform.video.frame.VideoFrame
import com.davils.kiro.platform.video.frame.internal.FramePool
import com.davils.kiro.platform.video.frame.internal.HeapPixels
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.time.Duration

internal class NativePicture(
    private val memory: MemorySegment,
    private val stride: Long,
    private val size: VideoSize,
    private val turn: PictureTurn = PictureTurn(),
) {
    private val isStraight = turn.turns == 0 && !turn.isMirrored
    private val upright = VideoSize(width = size.height, height = size.width).takeIf { turn.isLying } ?: size

    fun frame(time: Duration, pool: FramePool): VideoFrame {
        val bytes = pool.take(upright.width * upright.height * Limits.PIXEL)
        if (isStraight) copy(bytes)
        if (!isStraight) turn(bytes)
        cover(bytes)
        return VideoFrame(size = upright, time = time, pixels = HeapPixels(content = bytes, pool = pool))
    }

    private fun rowAt(row: Int): Long {
        val lifted = row + 1 - size.height
        val place = row.takeIf { stride > 0L } ?: lifted
        return place * stride
    }

    private fun copy(bytes: ByteArray) {
        val row = size.width * Limits.PIXEL
        repeat(size.height) { index ->
            MemorySegment.copy(memory, ValueLayout.JAVA_BYTE, rowAt(index), bytes, index * row, row)
        }
    }

    private fun turn(bytes: ByteArray) {
        val target = MemorySegment.ofArray(bytes)
        val pixel = ValueLayout.JAVA_INT_UNALIGNED
        val path = path()
        repeat(size.height) { row ->
            val line = memory.asSlice(rowAt(row), size.width.toLong() * Limits.PIXEL)
            val start = path.start + row * path.row
            repeat(size.width) { column ->
                target.setAtIndex(pixel, start + column * path.column, line.getAtIndex(pixel, column.toLong()))
            }
        }
    }

    private fun cover(bytes: ByteArray) {
        for (index in OPACITY until bytes.size step Limits.PIXEL) bytes[index] = FULL
    }

    private fun path(): Path {
        val width = upright.width.toLong()
        val lastRow = size.height - 1L
        val lastColumn = size.width - 1L
        val paths = listOf(
            Path(start = 0L, row = width, column = 1L),
            Path(start = lastRow, row = -1L, column = width),
            Path(start = lastRow * width + lastColumn, row = -width, column = -1L),
            Path(start = lastColumn * width, row = 1L, column = -width),
        )
        return paths[turn.turns].run { mirrored(lastColumn).takeIf { turn.isMirrored } ?: this }
    }

    private class Path(val start: Long, val row: Long, val column: Long) {
        fun mirrored(last: Long): Path = Path(start = start + last * column, row = row, column = -column)
    }

    private companion object {
        const val OPACITY: Int = 3
        const val FULL: Byte = -1
    }
}
