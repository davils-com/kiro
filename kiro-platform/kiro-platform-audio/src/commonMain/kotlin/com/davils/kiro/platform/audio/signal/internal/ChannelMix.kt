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

internal class ChannelMix(from: Int, private val to: Int) {
    private val sources = Speaker.of(from)
    private val targets = Speaker.of(to)
    private val weights: List<FloatArray> = scaled(targets.map(::rowOf))

    fun process(samples: FloatArray): FloatArray {
        if (sources == targets) return samples
        val frames = samples.size / sources.size
        return FloatArray(frames * to) { index ->
            val start = index / to * sources.size
            val row = weights[index % to]
            var sum = 0f
            for (channel in row.indices) sum += samples[start + channel] * row[channel]
            sum
        }
    }

    private fun rowOf(target: Speaker): FloatArray =
        FloatArray(sources.size) { index -> sharesOf(sources[index])[target] ?: 0f }

    private fun sharesOf(source: Speaker): Map<Speaker, Float> {
        if (source in targets) return mapOf(source to 1f)
        val isAlone = sources.size == 1
        return when (source) {
            Speaker.Low -> emptyMap()
            Speaker.Center -> spread(speakers = front, share = 1f.takeIf { isAlone } ?: SHARE)
            Speaker.Left, Speaker.Right -> mapOf(Speaker.Center to SHARE)
            Speaker.BackLeft -> firstOf(near = Speaker.SideLeft, far = Speaker.Left)
            Speaker.BackRight -> firstOf(near = Speaker.SideRight, far = Speaker.Right)
            Speaker.SideLeft -> firstOf(near = Speaker.BackLeft, far = Speaker.Left)
            Speaker.SideRight -> firstOf(near = Speaker.BackRight, far = Speaker.Right)
            Speaker.BackCenter -> behind()
        }
    }

    private fun firstOf(near: Speaker, far: Speaker): Map<Speaker, Float> {
        val shares = listOf(near to 1f, far to SHARE, Speaker.Center to HALF)
        return mapOf(shares.firstOrNull { share -> share.first in targets } ?: shares.last())
    }

    private fun behind(): Map<Speaker, Float> {
        val pair = listOf(back, sides, front).firstOrNull { speakers -> targets.containsAll(speakers) }
        return pair?.let { speakers -> spread(speakers = speakers, share = HALF.takeIf { pair == front } ?: SHARE) }
            ?: mapOf(Speaker.Center to HALF)
    }

    private fun spread(speakers: List<Speaker>, share: Float): Map<Speaker, Float> = speakers.associateWith { share }

    private companion object {
        const val HALF: Float = 0.5f
        val SHARE: Float = sqrt(HALF)
        val front: List<Speaker> = listOf(Speaker.Left, Speaker.Right)
        val back: List<Speaker> = listOf(Speaker.BackLeft, Speaker.BackRight)
        val sides: List<Speaker> = listOf(Speaker.SideLeft, Speaker.SideRight)

        fun scaled(rows: List<FloatArray>): List<FloatArray> {
            val loudest = rows.maxOf { row -> row.sum() }.coerceAtLeast(1f)
            return rows.map { row -> FloatArray(row.size) { index -> row[index] / loudest } }
        }
    }
}
