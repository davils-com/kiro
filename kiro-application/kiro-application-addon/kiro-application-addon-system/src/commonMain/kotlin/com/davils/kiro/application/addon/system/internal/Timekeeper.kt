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

package com.davils.kiro.application.addon.system.internal

import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Instant
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@OptIn(ExperimentalAtomicApi::class)
internal class Timekeeper(private val clock: Clock, private val timeSource: TimeSource.WithComparableMarks) {
    private val origin: TimeMark = timeSource.markNow()
    private val start: Instant = clock.now()
    private val baseline: AtomicLong = AtomicLong(offset().inWholeNanoseconds)

    fun now(): Instant = clock.now()

    fun mark(): TimeMark = timeSource.markNow()

    fun drift(): Duration = offset() - baseline.load().nanoseconds

    fun rebase(): Duration {
        val now = offset()
        val previous = baseline.exchange(now.inWholeNanoseconds)
        return now - previous.nanoseconds
    }

    override fun toString(): String = "Timekeeper"

    private fun offset(): Duration = clock.now() - start - origin.elapsedNow()
}
