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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds

private const val NO_DURATION: String = "none"

private val SECOND: Duration = 1.seconds

/**
 * The time of a [Timer]: a countdown from a duration to zero, or a stopwatch that counts up without an end.
 *
 * The state only holds the time; [rememberTimerState] moves it with the frames of the composition it is remembered
 * in, so a state made by hand stands still.
 *
 * @property duration the time a countdown starts from, or `null` for a stopwatch.
 * @param isInitiallyRunning whether the time runs from the beginning.
 * @throws IllegalArgumentException if [duration] is negative.
 * @since 1.0.0
 */
@Stable
public class TimerState(public val duration: Duration? = null, isInitiallyRunning: Boolean = false) {
    /**
     * The time that has run since the start or the last reset; it stops at [duration].
     *
     * @since 1.0.0
     */
    public var elapsed: Duration by mutableStateOf(Duration.ZERO)
        private set

    /**
     * Whether the time is running.
     *
     * @since 1.0.0
     */
    public var isRunning: Boolean by mutableStateOf(isInitiallyRunning)
        private set

    /**
     * The time left until a countdown reaches zero; [Duration.INFINITE] for a stopwatch.
     *
     * @since 1.0.0
     */
    public val remaining: Duration get() = duration?.minus(elapsed) ?: Duration.INFINITE

    /**
     * The time the timer shows: [remaining] for a countdown, [elapsed] for a stopwatch.
     *
     * @since 1.0.0
     */
    public val time: Duration get() = duration?.minus(elapsed) ?: elapsed

    /**
     * Whether a countdown has reached zero; a stopwatch never does.
     *
     * @since 1.0.0
     */
    public val isComplete: Boolean get() = duration?.let { end -> elapsed >= end } ?: false

    init {
        require(duration?.isNegative() != true) { "The duration of a timer must not be negative." }
    }

    /**
     * Starts the time from the beginning, also when it is running or has ended.
     *
     * @since 1.0.0
     */
    public fun start() {
        elapsed = Duration.ZERO
        isRunning = true
    }

    /**
     * Stops the time where it is.
     *
     * @since 1.0.0
     */
    public fun pause() {
        isRunning = false
    }

    /**
     * Lets the time run on from where it was paused; a countdown that has ended stays ended.
     *
     * @since 1.0.0
     */
    public fun resume() {
        isRunning = !isComplete
    }

    /**
     * Stops the time and brings it back to the beginning.
     *
     * @since 1.0.0
     */
    public fun reset() {
        isRunning = false
        elapsed = Duration.ZERO
    }

    internal suspend fun run(tick: Duration, onTick: (Duration) -> Unit, onComplete: () -> Unit) {
        var previous = withFrameNanos { nanos -> nanos }
        while (isRunning) {
            val now = withFrameNanos { nanos -> nanos }
            val ticks = elapsed.inWholeNanoseconds / tick.inWholeNanoseconds
            advance(by = (now - previous).nanoseconds)
            previous = now
            if (elapsed.inWholeNanoseconds / tick.inWholeNanoseconds != ticks) onTick(time)
            if (isComplete) finish(onComplete)
        }
    }

    internal fun advance(by: Duration) {
        val next = elapsed + by
        elapsed = duration?.let { end -> minOf(a = next, b = end) } ?: next
    }

    private fun finish(onComplete: () -> Unit) {
        isRunning = false
        onComplete()
    }

    override fun toString(): String {
        val length = duration?.toString() ?: NO_DURATION
        return "TimerState(duration=$length, elapsed=$elapsed, isRunning=$isRunning)"
    }
}

/**
 * Remembers the [TimerState] of a [Timer] and moves its time with the frames of the composition, so that a test moves
 * it with its clock.
 *
 * @param duration the time a countdown starts from, or `null` for a stopwatch; another duration gives a new state.
 * @param isInitiallyRunning whether the time runs from the beginning.
 * @param tick how often [onTick] is called while the time runs, positive.
 * @param onTick called with the time the timer shows whenever another [tick] has passed.
 * @param onComplete called once when a countdown reaches zero.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberTimerState(
    duration: Duration? = null,
    isInitiallyRunning: Boolean = false,
    tick: Duration = SECOND,
    onTick: (time: Duration) -> Unit = {},
    onComplete: () -> Unit = {},
): TimerState {
    require(tick.isPositive()) { "The tick of a timer must be positive." }
    val state = remember(duration) { TimerState(duration = duration, isInitiallyRunning = isInitiallyRunning) }
    val ticked by rememberUpdatedState(onTick)
    val completed by rememberUpdatedState(onComplete)
    LaunchedEffect(key1 = state, key2 = state.isRunning, key3 = tick) {
        if (state.isRunning) state.run(tick = tick, onTick = { time -> ticked(time) }, onComplete = { completed() })
    }
    return state
}
