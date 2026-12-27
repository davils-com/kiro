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

package com.davils.kiro.platform.video.play

import com.davils.kiro.platform.audio.play.PlayerStatus
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoInfo
import kotlin.time.Duration

/**
 * What a video player does at a moment.
 *
 * @property status what the player does.
 * @property info what the file says about the video, or `null` until it is open.
 * @property position how far the video played.
 * @property buffered up to where the pictures are ready.
 * @property dropped how many pictures of this video came too late and were left out, reckoned from the time between
 * the pictures around them.
 * @property failure why the video cannot be played, when [status] says so.
 * @since 1.0.0
 */
public class VideoState(
    public val status: PlayerStatus = PlayerStatus.Idle,
    public val info: VideoInfo? = null,
    public val position: Duration = Duration.ZERO,
    public val buffered: Duration = Duration.ZERO,
    public val dropped: Int = 0,
    public val failure: VideoFailure? = null,
) {
    /**
     * Returns a copy of this [VideoState] with the given values replaced and every other value kept.
     *
     * @param status the new value of [status].
     * @param info the new value of [info].
     * @param position the new value of [position].
     * @param buffered the new value of [buffered].
     * @param dropped the new value of [dropped].
     * @param failure the new value of [failure].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        status: PlayerStatus = this.status,
        info: VideoInfo? = this.info,
        position: Duration = this.position,
        buffered: Duration = this.buffered,
        dropped: Int = this.dropped,
        failure: VideoFailure? = this.failure,
    ): VideoState = VideoState(
        status = status,
        info = info,
        position = position,
        buffered = buffered,
        dropped = dropped,
        failure = failure,
    )

    override fun equals(other: Any?): Boolean = other is VideoState && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "VideoState(" +
        "status=$status, " +
        "info=${info ?: NONE}, " +
        "position=$position, " +
        "buffered=$buffered, " +
        "dropped=$dropped, " +
        "failure=${failure ?: NONE})"

    private fun values(): List<Any?> = listOf(status, info, position, buffered, dropped, failure)

    private companion object {
        const val NONE: String = "none"
    }
}
