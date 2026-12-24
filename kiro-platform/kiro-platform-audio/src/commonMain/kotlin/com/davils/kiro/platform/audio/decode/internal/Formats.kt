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

package com.davils.kiro.platform.audio.decode.internal

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.Limits

internal fun formatOf(rate: Long, channels: Int, position: Long): AudioFormat {
    val isDamaged = rate <= 0L || channels <= 0
    if (isDamaged) throw AudioException(AudioFailureReason.Damaged, position)
    val isKnown = rate in Limits.LOWEST_RATE..Limits.HIGHEST_RATE && channels <= Limits.CHANNELS
    if (!isKnown) throw AudioException(AudioFailureReason.Unsupported, position)
    return AudioFormat(sampleRate = rate.toInt(), channels = channels)
}
