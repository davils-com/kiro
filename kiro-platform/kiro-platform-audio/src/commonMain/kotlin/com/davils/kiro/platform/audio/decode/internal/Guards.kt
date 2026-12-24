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

import com.davils.kiro.platform.audio.AudioFailure
import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome

internal suspend inline fun <T> guarded(block: () -> T): Outcome<T, AudioFailure> = attempted(block).fold(
    onSuccess = { value -> Outcome.Success(value) },
    onFailure = { error -> Outcome.Failure(failureOf(error)) },
)

internal suspend inline fun <T> readable(position: Long, block: () -> T): T =
    attempted(block).getOrElse { throw AudioException(AudioFailureReason.Unreadable, position) }

internal fun <T> Outcome<T, AudioFailure>.orThrow(): T = when (this) {
    is Outcome.Success -> value
    is Outcome.Failure -> throw AudioException(failure)
}

internal fun failureOf(error: Throwable): AudioFailure =
    (error as? AudioException)?.failure ?: AudioFailure(AudioFailureReason.Damaged)
