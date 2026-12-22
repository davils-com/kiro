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

package com.davils.kiro.ui.core.typography

import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration

private const val SECONDS_PER_MINUTE: Long = 60L
private const val MINUTES_PER_HOUR: Long = 60L
private const val PADDED: Int = 2

/**
 * Writes the position in a recording the way a player shows it: `3:07`, or `1:03:07` from an hour on.
 *
 * @param duration the position; one before the start counts as the start.
 * @return the text.
 * @since 1.0.0
 */
@DavilsInternal
public fun clockOf(duration: Duration): String {
    val total = duration.coerceAtLeast(Duration.ZERO).inWholeSeconds
    val seconds = (total % SECONDS_PER_MINUTE).toString().padStart(PADDED, '0')
    val minutes = total / SECONDS_PER_MINUTE
    val hours = minutes / MINUTES_PER_HOUR
    if (hours == 0L) return "$minutes:$seconds"
    val within = (minutes % MINUTES_PER_HOUR).toString().padStart(PADDED, '0')
    return "$hours:$within:$seconds"
}
