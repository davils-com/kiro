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

package com.davils.kiro.platform.audio.output.internal.linux

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class PulseOutput : AudioOutput {
    override suspend fun devices(): List<AudioDevice> {
        check(Foreign.isAllowed) { "Native access is not allowed" }
        return withTimeout(PATIENCE) { PulseSession.open().use { session -> PulseSinks(session).list() } }
    }

    override suspend fun open(format: AudioFormat, device: AudioDevice?): AudioLine {
        check(Foreign.isAllowed) { "Native access is not allowed" }
        var line: AudioLine? = null
        builtOn({ line?.close() }) {
            withTimeout(PATIENCE) { line = PulseLine.open(format = format, device = device?.id) }
        }
        return checkNotNull(line) { "The sound server opened no line" }
    }

    private companion object {
        val PATIENCE: Duration = 5.seconds
    }
}
