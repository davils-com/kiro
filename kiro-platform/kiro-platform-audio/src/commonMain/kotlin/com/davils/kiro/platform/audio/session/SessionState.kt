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

package com.davils.kiro.platform.audio.session

import kotlin.time.Duration

/**
 * Where a player is, as the operating system shows it.
 *
 * @property now the sound, or `null` when there is none.
 * @property isPlaying whether it is heard.
 * @property position how far it has come.
 * @property speed how fast it runs, where `1` is as it was recorded.
 * @property hasNext whether a sound follows.
 * @property hasPrevious whether a sound comes before.
 * @throws IllegalArgumentException if [position] is negative or [speed] is not a positive number.
 * @since 1.0.0
 */
public class SessionState(
    public val now: NowPlaying? = null,
    public val isPlaying: Boolean = false,
    public val position: Duration = Duration.ZERO,
    public val speed: Float = 1f,
    public val hasNext: Boolean = false,
    public val hasPrevious: Boolean = false,
) {
    init {
        require(!position.isNegative()) { "No sound is at $position" }
        require(speed > 0f && speed.isFinite()) { "No sound runs at $speed" }
    }

    /**
     * Returns a copy of this [SessionState] with the given values replaced and every other value kept.
     *
     * @param now the new value of [now].
     * @param isPlaying the new value of [isPlaying].
     * @param position the new value of [position].
     * @param speed the new value of [speed].
     * @param hasNext the new value of [hasNext].
     * @param hasPrevious the new value of [hasPrevious].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        now: NowPlaying? = this.now,
        isPlaying: Boolean = this.isPlaying,
        position: Duration = this.position,
        speed: Float = this.speed,
        hasNext: Boolean = this.hasNext,
        hasPrevious: Boolean = this.hasPrevious,
    ): SessionState = SessionState(
        now = now,
        isPlaying = isPlaying,
        position = position,
        speed = speed,
        hasNext = hasNext,
        hasPrevious = hasPrevious,
    )

    override fun equals(other: Any?): Boolean = other is SessionState && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SessionState(" +
        "now=${now ?: "nothing"}, " +
        "isPlaying=$isPlaying, " +
        "position=$position, " +
        "speed=$speed, " +
        "hasNext=$hasNext, " +
        "hasPrevious=$hasPrevious)"

    private fun values(): List<Any?> = listOf(now, isPlaying, position, speed, hasNext, hasPrevious)
}
