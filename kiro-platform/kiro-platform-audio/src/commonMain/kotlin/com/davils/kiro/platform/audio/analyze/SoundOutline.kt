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

import kotlin.time.Duration

/**
 * The shape of a whole sound, small enough to draw.
 *
 * @property channels one outline for every channel.
 * @property length how long the sound lasts.
 * @since 1.0.0
 */
public class SoundOutline(public val channels: List<ChannelOutline>, public val length: Duration) {
    /**
     * Returns a copy of this [SoundOutline] with the given values replaced and every other value kept.
     *
     * @param channels the new value of [channels].
     * @param length the new value of [length].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(channels: List<ChannelOutline> = this.channels, length: Duration = this.length): SoundOutline =
        SoundOutline(channels = channels, length = length)

    override fun equals(other: Any?): Boolean = other is SoundOutline && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SoundOutline(channels=$channels, length=$length)"

    private fun values(): List<Any?> = listOf(channels, length)
}
