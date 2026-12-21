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

package com.davils.kiro.ui.components.primitive.layout

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.SnapSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Stable
internal class GlideState(private val scope: CoroutineScope) {
    private val offsets = mutableMapOf<Any, Animatable<Float, AnimationVector1D>>()
    private val places = mutableMapOf<Any, Int>()

    var slots: List<GlideSlot> = emptyList()
        private set

    var held: Any? by mutableStateOf(null)
        private set

    var heldTop: Float by mutableFloatStateOf(0f)
        private set

    fun slotOf(key: Any): GlideSlot? = slots.firstOrNull { slot -> slot.key == key }

    fun hold(key: Any) {
        val slot = slotOf(key) ?: return
        heldTop = slot.top.toFloat()
        held = key
    }

    fun drag(delta: Float, range: ClosedFloatingPointRange<Float>) {
        heldTop = (heldTop + delta).coerceIn(range)
    }

    fun release(motion: AnimationSpec<Float>) {
        val key = held ?: return
        val top = places[key]
        held = null
        if (top != null) glide(key = key, distance = heldTop - top, motion = motion)
    }

    fun settle(placed: List<GlideSlot>) {
        slots = placed
        val keys = placed.mapTo(HashSet()) { slot -> slot.key }
        places.keys.retainAll(keys)
        offsets.keys.retainAll(keys)
    }

    fun topOf(key: Any, top: Int, motion: AnimationSpec<Float>): Int {
        val before = places.put(key, top)
        if (key == held) return heldTop.roundToInt()
        if (before != null && before != top) {
            glide(key = key, distance = (offsets[key]?.value ?: 0f) + before - top, motion = motion)
        }
        return top + (offsets[key]?.value ?: 0f).roundToInt()
    }

    private fun glide(key: Any, distance: Float, motion: AnimationSpec<Float>) {
        if (motion is SnapSpec) {
            val _ = offsets.remove(key)
            return
        }
        val offset = Animatable(distance)
        offsets[key] = offset
        val _ = scope.launch { offset.animateTo(targetValue = 0f, animationSpec = motion) }
    }
}

@Composable
internal fun rememberGlideState(): GlideState {
    val scope = rememberCoroutineScope()
    return remember { GlideState(scope) }
}
