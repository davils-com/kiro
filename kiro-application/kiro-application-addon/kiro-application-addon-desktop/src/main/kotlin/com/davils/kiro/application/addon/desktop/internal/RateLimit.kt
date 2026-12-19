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

package com.davils.kiro.application.addon.desktop.internal

import kotlin.time.ComparableTimeMark
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

internal class RateLimit(private val maximum: Int, private val timeSource: TimeSource.WithComparableMarks) {
    private val sent: ArrayDeque<ComparableTimeMark> = ArrayDeque()

    @Synchronized
    fun tryTake(): Boolean {
        val now = timeSource.markNow()
        while (sent.isNotEmpty() && now - sent.first() >= WINDOW) sent.removeFirst()
        val isFree = sent.size < maximum
        if (isFree) sent.addLast(now)
        return isFree
    }

    private companion object {
        val WINDOW = 1.minutes
    }
}
