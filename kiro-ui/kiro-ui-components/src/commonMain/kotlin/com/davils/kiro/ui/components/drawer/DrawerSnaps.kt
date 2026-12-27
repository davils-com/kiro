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

package com.davils.kiro.ui.components.drawer

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs

private const val TOLERANCE: Float = 0.5f

@Stable
internal class DrawerSnaps(private val points: List<Float>, private val size: Float? = null) {
    init {
        require(points.isNotEmpty()) { "A drawer needs at least one snap point." }
    }

    private val mutex: MutatorMutex = MutatorMutex()

    var available: Float by mutableFloatStateOf(0f)
        private set

    private var fraction: Float by mutableFloatStateOf(points.first())

    private val stops: List<Float>
        get() {
            val fixed = size?.let { height -> listOf(height.coerceAtMost(available)) }
            return fixed ?: points.map { point -> point * available }
        }

    val shown: Float
        get() = fraction * available

    val share: Float
        get() = fraction

    val shares: ClosedFloatingPointRange<Float>
        get() = points.min()..points.max()

    val isAdjustable: Boolean
        get() = size == null && points.min() < points.max()

    val isAway: Boolean
        get() = shown < stops.first()

    fun measure(space: Float) {
        if (space == available) return
        available = space
        if (size != null) hold(stops.first())
    }

    fun drag(by: Float) {
        hold(shown + by)
    }

    fun targetOf(dismissFraction: Float): Float? {
        if (shown < stops.first() * (1f - dismissFraction)) return null
        return stops.minBy { stop -> abs(stop - shown) }
    }

    fun stopNear(share: Float): Float = stops.minBy { stop -> abs(stop - share * available) }

    fun stopAfter(isTaller: Boolean): Float {
        val taller = stops.filter { stop -> stop > shown + TOLERANCE }
        val lower = stops.filter { stop -> stop < shown - TOLERANCE }
        val next = taller.minOrNull().takeIf { isTaller } ?: lower.maxOrNull().takeIf { !isTaller }
        return next ?: stopNear(share)
    }

    suspend fun settle(target: Float, spec: FiniteAnimationSpec<Float>) {
        mutex.mutate {
            animate(initialValue = shown, targetValue = target, animationSpec = spec) { value, _ -> hold(value) }
        }
    }

    suspend fun rest(spec: FiniteAnimationSpec<Float>) {
        settle(target = stops.first(), spec = spec)
    }

    private fun hold(height: Float) {
        if (available > 0f) fraction = (height / available).coerceIn(minimumValue = 0f, maximumValue = 1f)
    }
}
