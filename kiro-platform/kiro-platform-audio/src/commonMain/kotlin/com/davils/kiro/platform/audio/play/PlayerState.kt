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

package com.davils.kiro.platform.audio.play

import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioInfo
import kotlin.time.Duration

/**
 * Where a player is.
 *
 * @property status what the player does.
 * @property item the sound that is heard, or `null` when the queue is empty.
 * @property position how far into the sound the player is, as it is heard.
 * @property buffered how far the sound is decoded in advance.
 * @property info what the file says about the sound, or `null` until it is open.
 * @property failure why the player cannot go on, or `null` unless [status] is [PlayerStatus.Failed].
 * @property isHeld whether the system holds the sound back until a person allows it, as a browser does until the page
 * is touched. The player stays in [PlayerStatus.Loading] meanwhile and goes on by itself.
 * @since 1.0.0
 */
public class PlayerState(
    public val status: PlayerStatus = PlayerStatus.Idle,
    public val item: PlayerItem? = null,
    public val position: Duration = Duration.ZERO,
    public val buffered: Duration = Duration.ZERO,
    public val info: AudioInfo? = null,
    public val failure: AudioFailure? = null,
    public val isHeld: Boolean = false,
) {
    /**
     * Returns a copy of this [PlayerState] with the given values replaced and every other value kept.
     *
     * @param status the new value of [status].
     * @param item the new value of [item].
     * @param position the new value of [position].
     * @param buffered the new value of [buffered].
     * @param info the new value of [info].
     * @param failure the new value of [failure].
     * @param isHeld the new value of [isHeld].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        status: PlayerStatus = this.status,
        item: PlayerItem? = this.item,
        position: Duration = this.position,
        buffered: Duration = this.buffered,
        info: AudioInfo? = this.info,
        failure: AudioFailure? = this.failure,
        isHeld: Boolean = this.isHeld,
    ): PlayerState = PlayerState(
        status = status,
        item = item,
        position = position,
        buffered = buffered,
        info = info,
        failure = failure,
        isHeld = isHeld,
    )

    override fun equals(other: Any?): Boolean = other is PlayerState && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PlayerState(" +
        "status=$status, " +
        "item=${item ?: NONE}, " +
        "position=$position, " +
        "buffered=$buffered, " +
        "info=${info ?: NONE}, " +
        "failure=${failure ?: NONE}, " +
        "isHeld=$isHeld)"

    private fun values(): List<Any?> = listOf(status, item, position, buffered, info, failure, isHeld)

    private companion object {
        const val NONE: String = "none"
    }
}
