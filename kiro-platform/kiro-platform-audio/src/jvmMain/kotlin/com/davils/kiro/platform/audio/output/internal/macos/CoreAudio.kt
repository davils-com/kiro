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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal object CoreAudio {
    const val SYSTEM: Int = 1
    private const val CODE_BITS: Int = 8
    private const val LIBRARIES: String = "/System/Library/Frameworks"
    private val queues: SymbolLookup by lazy { Foreign.library("$LIBRARIES/AudioToolbox.framework/AudioToolbox") }
    private val objects: SymbolLookup by lazy { Foreign.library("$LIBRARIES/CoreAudio.framework/CoreAudio") }

    fun codeOf(text: String): Int = text.fold(0) { code, char -> code shl CODE_BITS or char.code }

    fun queue(function: String, vararg arguments: Any) {
        val status = Foreign.integer(queues.find(function).orElseThrow(), arguments.asList())
        check(status == 0) { "$function failed with $status" }
    }

    fun property(id: Int, name: String, scope: String = "glob"): ByteArray? = Arena.ofConfined().use { arena ->
        val address = arena.allocateFrom(ValueLayout.JAVA_INT, codeOf(name), codeOf(scope), 0)
        val size = arena.allocate(ValueLayout.JAVA_INT)
        val none = MemorySegment.NULL
        val asked = listOf(id, address, 0, none, size)
        if (Foreign.integer(symbol("AudioObjectGetPropertyDataSize"), asked) != 0) return null
        val room = maxOf(a = size.get(ValueLayout.JAVA_INT, 0L), b = 1)
        val data = arena.allocate(room.toLong(), Long.SIZE_BYTES.toLong())
        val status = Foreign.integer(symbol("AudioObjectGetPropertyData"), asked + data)
        val length = size.get(ValueLayout.JAVA_INT, 0L).toLong()
        val bytes = data.asSlice(0L, length).toArray(ValueLayout.JAVA_BYTE)
        return bytes.takeIf { status == 0 }
    }

    private fun symbol(name: String): MemorySegment = objects.find(name).orElseThrow()
}
