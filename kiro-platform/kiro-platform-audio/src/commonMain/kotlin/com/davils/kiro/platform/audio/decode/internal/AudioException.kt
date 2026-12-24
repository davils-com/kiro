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
import kotlin.coroutines.ExperimentalStdlibCoroutineSupportApi
import kotlin.coroutines.debug.StackTraceRecoverable

@OptIn(ExperimentalStdlibCoroutineSupportApi::class)
internal class AudioException(val failure: AudioFailure) :
    Exception("A sound cannot be read: $failure"),
    StackTraceRecoverable<AudioException> {
    constructor(reason: AudioFailureReason, position: Long = 0L) : this(AudioFailure(reason, position))

    override fun copyForStackTraceRecovery(): AudioException = AudioException(failure)
}
