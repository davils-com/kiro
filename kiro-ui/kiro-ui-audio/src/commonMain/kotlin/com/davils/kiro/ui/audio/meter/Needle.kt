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

package com.davils.kiro.ui.audio.meter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.davils.kiro.ui.core.motion.Motion
import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

internal class Needle(start: Float) {
    var value: Float by mutableFloatStateOf(start)
        private set
    private var last: Long? = null

    fun jump(target: Float) {
        value = target
        last = null
    }

    suspend fun follow(target: Float, way: Float, response: Duration) {
        while (value != target) {
            withFrameNanos { now ->
                val passed = (now - (last ?: now)).nanoseconds
                last = now
                move(target = target, step = way * (passed / response).toFloat())
            }
        }
        last = null
    }

    private fun move(target: Float, step: Float) {
        val rest = target - value
        val near = value + rest.coerceIn(minimumValue = -step, maximumValue = step)
        value = target.takeIf { abs(rest) <= step } ?: near
    }
}

@Composable
internal fun fallingTo(target: Float, response: Duration, motion: Motion): Float {
    val needle = remember { Needle(target) }
    val isStill = motion.isReduced || !response.isPositive()
    LaunchedEffect(target, isStill, response) {
        if (isStill || target >= needle.value) needle.jump(target)
        needle.follow(target = target, way = 1f, response = response)
    }
    return target.takeIf { isStill } ?: maxOf(a = target, b = needle.value)
}

@Composable
internal fun movingTo(target: Float, way: Float, response: Duration, motion: Motion): Float {
    val needle = remember { Needle(target) }
    val isStill = motion.isReduced || !response.isPositive()
    LaunchedEffect(target, isStill, response) {
        if (isStill) needle.jump(target)
        needle.follow(target = target, way = way, response = response)
    }
    return target.takeIf { isStill } ?: needle.value
}
