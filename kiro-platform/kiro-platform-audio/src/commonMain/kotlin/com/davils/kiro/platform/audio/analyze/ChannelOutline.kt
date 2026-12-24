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

package com.davils.kiro.platform.audio.analyze

/**
 * The shape of one channel, cut into pieces of the same length.
 *
 * @property lowest the smallest sample of every piece.
 * @property highest the largest sample of every piece.
 * @property mean the root mean square of every piece.
 * @throws IllegalArgumentException if the lists differ in length.
 * @since 1.0.0
 */
public class ChannelOutline(
    public val lowest: List<Float>,
    public val highest: List<Float>,
    public val mean: List<Float>,
) {
    init {
        require(lowest.size == highest.size && highest.size == mean.size) { "Every piece needs all three values" }
    }

    /**
     * Returns a copy of this [ChannelOutline] with the given values replaced and every other value kept.
     *
     * @param lowest the new value of [lowest].
     * @param highest the new value of [highest].
     * @param mean the new value of [mean].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        lowest: List<Float> = this.lowest,
        highest: List<Float> = this.highest,
        mean: List<Float> = this.mean,
    ): ChannelOutline = ChannelOutline(lowest = lowest, highest = highest, mean = mean)

    override fun equals(other: Any?): Boolean = other is ChannelOutline && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ChannelOutline(pieces=${mean.size})"

    private fun values(): List<Any?> = listOf(lowest, highest, mean)
}
