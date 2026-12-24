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

package com.davils.kiro.platform.audio.output

import com.davils.kiro.platform.audio.output.internal.DesktopSystem
import com.davils.kiro.platform.audio.output.internal.FallbackOutput
import com.davils.kiro.platform.audio.output.internal.JavaSoundOutput
import com.davils.kiro.platform.audio.output.internal.linux.PulseOutput
import com.davils.kiro.platform.audio.output.internal.macos.QueueOutput
import com.davils.kiro.platform.audio.output.internal.windows.WasapiOutput

/**
 * Returns Core Audio on macOS, WASAPI on Windows and PulseAudio or PipeWire on Linux, each followed by Java Sound.
 *
 * @return the output.
 * @since 1.0.0
 */
public actual fun systemAudioOutput(): AudioOutput {
    val native = when (DesktopSystem.current) {
        DesktopSystem.MacOs -> QueueOutput()
        DesktopSystem.Windows -> WasapiOutput()
        DesktopSystem.Linux -> PulseOutput()
        DesktopSystem.Unknown -> null
    }
    return native?.let { output -> FallbackOutput(first = output, second = JavaSoundOutput()) } ?: JavaSoundOutput()
}
