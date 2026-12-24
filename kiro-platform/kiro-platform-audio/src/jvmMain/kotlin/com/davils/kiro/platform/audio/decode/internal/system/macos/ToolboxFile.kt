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

package com.davils.kiro.platform.audio.decode.internal.system.macos

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.decode.internal.system.SystemSound
import com.davils.kiro.platform.audio.output.internal.macos.CoreAudio
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal class ToolboxFile private constructor(private val file: MemorySegment, val sheet: MemorySegment) {
    val arena: Arena = Arena.ofShared()

    fun close() {
        val _ = Toolbox.status("ExtAudioFileDispose", sheet)
        val _ = Toolbox.status("AudioFileClose", file)
        arena.close()
    }

    companion object {
        private val containers: Map<AudioContainer, String> =
            mapOf(AudioContainer.Mp4 to "m4af", AudioContainer.Ogg to "Oggf")

        fun open(source: NativeBytes, sound: SystemSound): ToolboxFile? = Arena.ofConfined().use { arena ->
            val found = arena.allocate(ValueLayout.ADDRESS)
            val none = MemorySegment.NULL
            val arguments = listOf(source.handle, Toolbox.read, none, Toolbox.size, none, hintOf(sound), found)
            val status = Toolbox.status("AudioFileOpenWithCallbacks", arguments)
            val file = found.get(ValueLayout.ADDRESS, 0L).takeIf { status == 0 }
            file?.let { opened -> wrapped(file = opened, found = found) }
        }

        private fun wrapped(file: MemorySegment, found: MemorySegment): ToolboxFile? {
            val isWrapped = Toolbox.status("ExtAudioFileWrapAudioFileID", file, 0.toByte(), found) == 0
            if (!isWrapped) {
                val _ = Toolbox.status("AudioFileClose", file)
            }
            val sheet = found.get(ValueLayout.ADDRESS, 0L).takeIf { isWrapped }
            return sheet?.let { wrapping -> ToolboxFile(file = file, sheet = wrapping) }
        }

        private fun hintOf(sound: SystemSound): Int {
            val name = containers[sound.container] ?: "adts".takeIf { sound.codec == AudioCodec.Aac }
            return name?.let(CoreAudio::codeOf) ?: 0
        }
    }
}
