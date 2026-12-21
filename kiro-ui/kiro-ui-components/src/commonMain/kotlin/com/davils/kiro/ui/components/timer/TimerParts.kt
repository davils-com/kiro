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

package com.davils.kiro.ui.components.timer

import kotlin.time.Duration

internal class TimerParts(units: List<TimerUnit>) {
    private val shown: List<TimerUnit> = units.distinct().sorted()

    init {
        require(shown.isNotEmpty()) { "A timer shows at least one unit." }
    }

    fun of(time: Duration, isRoundedUp: Boolean): Map<TimerUnit, Long> {
        val smallest = shown.last().length.inWholeMilliseconds
        val shownTime = time.coerceAtLeast(minimumValue = Duration.ZERO)
        val whole = shownTime.inWholeMilliseconds / smallest
        val isCut = shownTime.inWholeNanoseconds > whole * smallest * NANOS_PER_MILLI
        var rest = whole + (1L.takeIf { isRoundedUp && isCut } ?: 0L)
        return shown.associateWith { unit ->
            val size = unit.length.inWholeMilliseconds / smallest
            val count = rest / size
            rest -= count * size
            count
        }
    }

    override fun equals(other: Any?): Boolean = other is TimerParts && shown == other.shown

    override fun hashCode(): Int = shown.hashCode()

    private companion object {
        const val NANOS_PER_MILLI: Long = 1_000_000L
    }
}
