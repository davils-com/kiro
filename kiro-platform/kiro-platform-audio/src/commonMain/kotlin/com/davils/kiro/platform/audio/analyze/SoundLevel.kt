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
 * How loud one channel is.
 *
 * @property peak the largest sample without its sign, `1` being the loudest a format allows.
 * @property mean the root mean square, which comes close to how loud the channel is heard.
 * @since 1.0.0
 */
public class SoundLevel(public val peak: Float, public val mean: Float) {
    /**
     * Returns a copy of this [SoundLevel] with the given values replaced and every other value kept.
     *
     * @param peak the new value of [peak].
     * @param mean the new value of [mean].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(peak: Float = this.peak, mean: Float = this.mean): SoundLevel = SoundLevel(peak = peak, mean = mean)

    override fun equals(other: Any?): Boolean = other is SoundLevel && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SoundLevel(peak=$peak, mean=$mean)"

    private fun values(): List<Any?> = listOf(peak, mean)
}
