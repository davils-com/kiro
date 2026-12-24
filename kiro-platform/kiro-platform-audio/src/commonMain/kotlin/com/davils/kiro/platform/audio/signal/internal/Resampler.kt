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

package com.davils.kiro.platform.audio.signal.internal

import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin
import kotlin.math.sqrt

internal class Resampler(private val channels: Int, from: Int, to: Int) {
    private val divisor = divisorOf(first = from, second = to)
    private val step = from / divisor
    private val parts = to / divisor
    private val scale = minOf(a = 1.0, b = to.toDouble() / from) * ROLL_OFF
    private val reach = ceil(CROSSINGS / scale).toInt()
    private val table = FloatArray(reach * PHASES + 2) { index -> kernel(index.toDouble() / PHASES) }
    private val weights = FloatArray(reach * 2)
    private var kept = FloatArray((reach - 1) * channels)
    private var center = reach - 1
    private var rest = 0
    private var taken = 0L
    private var given = 0L

    fun process(samples: FloatArray): FloatArray {
        taken += samples.size / channels
        kept += samples
        val frames = kept.size / channels
        val count = readyOf(frames)
        val ready = FloatArray(count * channels)
        repeat(count) { index ->
            write(into = ready, start = index * channels)
            rest += step
            center += rest / parts
            rest %= parts
        }
        val unused = (center - reach + 1).coerceIn(minimumValue = 0, maximumValue = frames)
        kept = kept.copyOfRange(fromIndex = unused * channels, toIndex = kept.size)
        center -= unused
        given += count
        return ready
    }

    private fun readyOf(frames: Int): Int {
        val room = (frames - reach - center).toLong() * parts - rest
        return ((room + step - 1) / step).coerceAtLeast(0L).toInt()
    }

    fun finish(): FloatArray {
        val total = (taken * parts + step - 1) / step
        val missing = total - given
        val tail = process(FloatArray((reach * 2 + 1) * channels))
        return tail.copyOf(minOf(a = missing.toInt() * channels, b = tail.size))
    }

    private fun write(into: FloatArray, start: Int) {
        val fraction = rest.toFloat() / parts
        for (index in weights.indices) {
            val distance = index - reach + 1 - fraction
            weights[index] = weightAt(distance.takeIf { value -> value >= 0f } ?: -distance)
        }
        val from = (center - reach + 1) * channels
        for (channel in 0..<channels) {
            var sum = 0f
            for (index in weights.indices) sum += kept[from + index * channels + channel] * weights[index]
            into[start + channel] = sum
        }
    }

    private fun weightAt(distance: Float): Float {
        val place = distance * PHASES
        val index = place.toInt().coerceAtMost(table.size - 2)
        val part = (place - index).coerceAtMost(1f)
        return table[index] * (1 - part) + table[index + 1] * part
    }

    private fun kernel(distance: Double): Float {
        val within = distance / reach
        if (within >= 1.0) return 0f
        val angle = PI * scale * distance
        val wave = (sin(angle) / angle).takeIf { angle > 0.0 } ?: 1.0
        return (scale * wave * bessel(SHAPE * sqrt(1 - within * within)) / bessel(SHAPE)).toFloat()
    }

    private companion object {
        const val PHASES: Int = 512
        const val CROSSINGS: Double = 32.0
        const val ROLL_OFF: Double = 0.95
        const val SHAPE: Double = 9.0
        const val TERMS: Int = 32

        fun bessel(value: Double): Double {
            var term = 1.0
            var sum = 1.0
            for (index in 1..TERMS) {
                term *= value / (2 * index) * (value / (2 * index))
                sum += term
            }
            return sum
        }

        tailrec fun divisorOf(first: Int, second: Int): Int {
            if (second == 0) return first
            return divisorOf(first = second, second = first % second)
        }
    }
}
