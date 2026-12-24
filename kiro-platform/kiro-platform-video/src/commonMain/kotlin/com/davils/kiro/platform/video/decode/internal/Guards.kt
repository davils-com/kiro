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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.audio.source.MediaReader
import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.ByteString

internal suspend fun <A, T> guarded(argument: A, block: suspend (A) -> T): Outcome<T, VideoFailure> =
    guarded { block(argument) }

internal suspend inline fun <T> guarded(block: () -> T): Outcome<T, VideoFailure> = attempted(block).fold(
    onSuccess = { value -> Outcome.Success(value) },
    onFailure = { error -> Outcome.Failure(failureOf(error)) },
)

internal suspend fun <T> readable(block: suspend () -> T): T =
    attempted { block() }.getOrElse { throw VideoException(VideoFailureReason.Unreadable) }

internal fun <T> Outcome<T, VideoFailure>.orThrow(): T = when (this) {
    is Outcome.Success -> value
    is Outcome.Failure -> throw VideoException(failure)
}

internal fun failureOf(error: Throwable): VideoFailure =
    (error as? VideoException)?.failure ?: VideoFailure(VideoFailureReason.Damaged)

internal suspend fun headOf(reader: MediaReader): ByteString {
    val bytes = ByteArray(Limits.HEAD)
    var count = 0
    var read = 1
    while (count < bytes.size && read > 0) {
        read = readable {
            reader.read(at = count.toLong(), into = bytes, offset = count, length = bytes.size - count)
        }
        if (read > 0) count += read
    }
    return ByteString(bytes, startIndex = 0, endIndex = count)
}
