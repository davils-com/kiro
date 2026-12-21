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

package com.davils.kiro.ui.effects.animatedbeam

internal class BeamTravel {
    var tail: Float = 0f
        private set

    var head: Float = 0f
        private set

    val isShown: Boolean
        get() = head > tail

    fun update(nanos: Long, period: Long, delay: Long, length: Float, isReversed: Boolean) {
        val cycle = period + delay
        val elapsed = nanos % cycle.coerceAtLeast(minimumValue = 1L) - delay
        if (period <= 0L || elapsed < 0L) {
            tail = 0f
            head = 0f
            return
        }
        val front = elapsed.toFloat() / period * (1f + length)
        val back = front - length
        val near = back.coerceIn(minimumValue = 0f, maximumValue = 1f)
        val far = front.coerceIn(minimumValue = 0f, maximumValue = 1f)
        tail = (1f - far).takeIf { isReversed } ?: near
        head = (1f - near).takeIf { isReversed } ?: far
    }
}
