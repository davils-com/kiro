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

package com.davils.kiro.ui.media.videoplayer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.time.Duration

private const val SECONDS_PER_MINUTE: Long = 60L
private const val MINUTES_PER_HOUR: Long = 60L
private const val PADDED: Int = 2

internal val DEFAULT_RATES: List<Float> = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)

/**
 * Remembers a [VideoPlayerState] for a video of a length.
 *
 * @param duration the length of the video.
 * @return the state, the same one for as long as the call stays in the composition.
 * @since 1.0.0
 */
@Composable
public fun rememberVideoPlayerState(duration: Duration): VideoPlayerState =
    remember { VideoPlayerState(duration = duration) }

internal fun fractionOf(time: Duration, duration: Duration): Float {
    val total = duration.inWholeMilliseconds
    val fraction = (time.inWholeMilliseconds.toFloat() / total).takeIf { total > 0L } ?: 0f
    return fraction.coerceIn(minimumValue = 0f, maximumValue = 1f)
}

internal fun clockOf(time: Duration): String {
    val total = time.coerceAtLeast(Duration.ZERO).inWholeSeconds
    val seconds = (total % SECONDS_PER_MINUTE).toString().padStart(PADDED, '0')
    val minutes = total / SECONDS_PER_MINUTE
    val hours = minutes / MINUTES_PER_HOUR
    val within = (minutes % MINUTES_PER_HOUR).toString().padStart(PADDED, '0')
    return "$hours:$within:$seconds".takeIf { hours > 0L } ?: "$minutes:$seconds"
}
