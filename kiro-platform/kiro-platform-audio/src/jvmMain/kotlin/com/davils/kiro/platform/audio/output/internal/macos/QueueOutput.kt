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

package com.davils.kiro.platform.audio.output.internal.macos

import com.davils.kiro.platform.audio.AudioFormat
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.output.AudioDevice
import com.davils.kiro.platform.audio.output.AudioLine
import com.davils.kiro.platform.audio.output.AudioOutput
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.CoreFoundation
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class QueueOutput : AudioOutput {
    override suspend fun devices(): List<AudioDevice> {
        if (!Foreign.isAllowed) return emptyList()
        val default = CoreAudio.property(id = CoreAudio.SYSTEM, name = "dOut")?.little(index = 0, size = Int.SIZE_BYTES)
        val list = CoreAudio.property(id = CoreAudio.SYSTEM, name = "dev#") ?: ByteArray(0)
        val ids = (list.indices step Int.SIZE_BYTES).map { at -> list.little(index = at, size = Int.SIZE_BYTES) }
        return ids.mapNotNull { id -> deviceOf(id = id.toInt(), isDefault = id == default) }
    }

    override suspend fun open(format: AudioFormat, device: AudioDevice?): AudioLine {
        check(Foreign.isAllowed) { "Native access is not allowed" }
        val isHere = device == null || devices().any { found -> found.id == device.id }
        check(isHere) { "The chosen device is not here" }
        return QueueLine(format = format, device = device?.id)
    }

    private fun deviceOf(id: Int, isDefault: Boolean): AudioDevice? {
        val streams = CoreAudio.property(id = id, name = "stm#", scope = "outp") ?: ByteArray(0)
        val uid = textOf(id = id, name = "uid ").takeIf { streams.isNotEmpty() } ?: return null
        return AudioDevice(id = uid, name = textOf(id = id, name = "lnam") ?: uid, isDefault = isDefault)
    }

    private fun textOf(id: Int, name: String): String? {
        val bytes = CoreAudio.property(id = id, name = name)?.takeIf { found -> found.size == Long.SIZE_BYTES }
        val string = MemorySegment.ofAddress(bytes?.little(index = 0, size = Long.SIZE_BYTES) ?: return null)
        val text = CoreFoundation.text(string = string, maxLength = LONGEST)
        if (string.address() != 0L) CoreFoundation.release(string)
        return text
    }

    private companion object {
        const val LONGEST: Int = 1_024
    }
}
