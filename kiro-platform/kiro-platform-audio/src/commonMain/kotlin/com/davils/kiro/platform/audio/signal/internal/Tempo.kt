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

import kotlin.math.sqrt

internal class Tempo(private val channels: Int, sampleRate: Int) {
    private val hop = sampleRate / HOPS
    private val reach = hop / 2
    private val rise = FloatArray(hop) { index -> (index + HALF) / hop }
    private var kept = FloatArray(0)
    private var natural = 0
    private var target = 0.0
    private var isRunning = false

    val pending: Int get() = kept.size / channels - natural

    fun process(samples: FloatArray, speed: Float): FloatArray {
        if (speed == 1f && !isRunning) return samples
        isRunning = true
        kept += samples
        val ready = mutableListOf<FloatArray>()
        while (isFilled()) ready += piece(speed)
        drop()
        return joined(ready)
    }

    fun finish(): FloatArray {
        val start = (natural * channels).coerceAtMost(kept.size)
        val rest = kept.copyOfRange(fromIndex = start, toIndex = kept.size)
        reset()
        return rest
    }

    fun reset() {
        kept = FloatArray(0)
        natural = 0
        target = 0.0
        isRunning = false
    }

    private fun isFilled(): Boolean {
        val last = maxOf(a = target.toInt() + reach, b = natural)
        return last + hop <= kept.size / channels
    }

    private fun piece(speed: Float): FloatArray {
        val start = bestStart()
        val piece = FloatArray(hop * channels) { index ->
            val share = rise[index / channels]
            kept[natural * channels + index] * (1 - share) + kept[start * channels + index] * share
        }
        natural = start + hop
        target += hop * speed.toDouble()
        return piece
    }

    private fun bestStart(): Int {
        val center = target.toInt()
        var best = natural.takeIf { start -> start in center - reach..center + reach } ?: center
        var likeness = likenessOf(best)
        for (start in (center - reach).coerceAtLeast(0)..center + reach step COARSE) {
            val found = likenessOf(start)
            if (found > likeness) {
                best = start
                likeness = found
            }
        }
        return best
    }

    private fun likenessOf(start: Int): Float {
        var both = 0f
        var own = SMALLEST
        for (index in 0..<hop * channels step COARSE) {
            val sample = kept[start * channels + index]
            both += sample * kept[natural * channels + index]
            own += sample * sample
        }
        return both / sqrt(own)
    }

    private fun drop() {
        val unused = minOf(a = natural, b = target.toInt() - reach).coerceAtLeast(0)
        kept = kept.copyOfRange(fromIndex = unused * channels, toIndex = kept.size)
        natural -= unused
        target -= unused
    }

    private fun joined(pieces: List<FloatArray>): FloatArray {
        val size = hop * channels
        return FloatArray(pieces.size * size) { index -> pieces[index / size][index % size] }
    }

    private companion object {
        const val HOPS: Int = 50
        const val HALF: Float = 0.5f
        const val COARSE: Int = 3
        const val SMALLEST: Float = 1e-9f
    }
}
