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

package com.davils.kiro.platform.audio.output.internal.windows

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kiro.platform.foreign.windows.WindowsSpeaker
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class WasapiOutput : AudioOutput {
    override suspend fun devices(): List<AudioDevice> {
        checkPresent()
        val usual = WindowsSpeaker.usualEndpoint()
        return WindowsSpeaker.endpoints().map { [id, name] ->
            AudioDevice(id = id, name = name.ifEmpty { id }, isDefault = id == usual)
        }
    }

    override suspend fun open(format: AudioFormat, device: AudioDevice?): AudioLine {
        checkPresent()
        return WasapiLine(format = format, device = device?.id)
    }

    private fun checkPresent() {
        check(Foreign.isAllowed) { "Native access is not allowed" }
        check(NativeLibrary.isPresent) { "The native library of Kiro is not here" }
    }
}
