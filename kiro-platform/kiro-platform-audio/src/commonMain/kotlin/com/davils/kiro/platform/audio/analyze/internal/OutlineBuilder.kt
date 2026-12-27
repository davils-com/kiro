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

package com.davils.kiro.platform.audio.analyze.internal

import com.davils.kiro.platform.audio.AudioBlock
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.analyze.ChannelOutline
import com.davils.kiro.platform.audio.analyze.SoundOutline
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.seconds

internal class OutlineBuilder(private val format: AudioFormat, private val pieces: Int) {
    private val rooms = pieces * 2
    private val lowest = List(format.channels) { FloatArray(rooms) { Float.POSITIVE_INFINITY } }
    private val highest = List(format.channels) { FloatArray(rooms) { Float.NEGATIVE_INFINITY } }
    private val squares = List(format.channels) { DoubleArray(rooms) }
    private var width = 1L
    private var frames = 0L

    fun add(block: AudioBlock) {
        for (frame in 0..<block.frames) {
            if (frames == width * rooms) halve()
            val room = (frames / width).toInt()
            for (channel in 0..<format.channels) add(sample = block[frame, channel], channel = channel, room = room)
            frames++
        }
    }

    private fun add(sample: Float, channel: Int, room: Int) {
        lowest[channel][room] = minOf(a = lowest[channel][room], b = sample)
        highest[channel][room] = maxOf(a = highest[channel][room], b = sample)
        squares[channel][room] += sample.toDouble() * sample
    }

    private fun halve() {
        for (channel in 0..<format.channels) {
            merge(values = lowest[channel], rest = Float.POSITIVE_INFINITY, join = ::minOf)
            merge(values = highest[channel], rest = Float.NEGATIVE_INFINITY, join = ::maxOf)
            val sums = squares[channel]
            for (room in 0..<pieces) sums[room] = sums[room * 2] + sums[room * 2 + 1]
            sums.fill(element = 0.0, fromIndex = pieces, toIndex = rooms)
        }
        width *= 2
    }

    private fun merge(values: FloatArray, rest: Float, join: (Float, Float) -> Float) {
        for (room in 0..<pieces) values[room] = join(values[room * 2], values[room * 2 + 1])
        values.fill(element = rest, fromIndex = pieces, toIndex = rooms)
    }

    fun build(): SoundOutline {
        val used = ((frames + width - 1) / width).toInt()
        val count = minOf(a = pieces, b = used)
        val channels = List(format.channels) { channel -> outlineOf(channel = channel, used = used, count = count) }
        return SoundOutline(channels = channels, length = (frames.toDouble() / format.sampleRate).seconds)
    }

    private fun outlineOf(channel: Int, used: Int, count: Int): ChannelOutline {
        val rooms = List(count) { piece -> edgeOf(piece, used, count)..<edgeOf(piece + 1, used, count) }
        return ChannelOutline(
            lowest = rooms.map { range -> range.minOf { room -> lowest[channel][room] } },
            highest = rooms.map { range -> range.maxOf { room -> highest[channel][room] } },
            mean = rooms.map { range -> meanOf(channel = channel, range = range) },
        )
    }

    private fun edgeOf(piece: Int, used: Int, count: Int): Int = (piece.toLong() * used / count).toInt()

    private fun meanOf(channel: Int, range: IntRange): Float {
        val count = minOf(a = (range.last + 1) * width, b = frames) - range.first * width
        return sqrt(range.sumOf { room -> squares[channel][room] } / count).toFloat()
    }
}
