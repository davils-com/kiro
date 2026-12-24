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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.audio.session.internal.windows

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.windows.ComObject
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

@DavilsPlatformBinding
internal object WindowsRuntime {
    private const val QUERY: Int = 0

    private val base: SymbolLookup by lazy {
        check(ComObject.prepare()) { "Windows lends no objects" }
        Foreign.library("combase")
    }
    private val shell: SymbolLookup by lazy { Foreign.library("shlwapi") }
    private val core: SymbolLookup by lazy { Foreign.library("shcore") }

    fun factory(name: String, shape: String): ComObject = Arena.ofConfined().use { arena ->
        text(name) { type ->
            ComObject.asked { found ->
                check(ask(base, "RoGetActivationFactory", type, ComObject.idOf(arena, shape), found))
            }
        }
    }

    fun instance(name: String, shape: String): ComObject {
        val made = text(name) { type ->
            ComObject.asked { found -> check(ask(base, "RoActivateInstance", type, found)) }
        }
        return made.use { instance -> shaped(instance, shape) }
    }

    fun shaped(instance: ComObject, shape: String): ComObject = Arena.ofConfined().use { arena ->
        instance.ask(QUERY, ComObject.idOf(arena, shape))
    }

    inline fun <T> text(value: String, block: (MemorySegment) -> T): T {
        val text = textOf(value)
        try {
            return block(text)
        } finally {
            val _ = ask(base, "WindowsDeleteString", text)
        }
    }

    fun stream(bytes: ByteArray, shape: String): ComObject = Arena.ofConfined().use { arena ->
        val memory = arena.allocate(bytes.size.toLong())
        MemorySegment.copy(bytes, 0, memory, ValueLayout.JAVA_BYTE, 0L, bytes.size)
        val plain = Foreign.pointer(symbol(shell, "SHCreateMemStream"), listOf(memory, bytes.size))
        check(plain.address() != 0L) { "Windows lends no memory for a cover" }
        ComObject.of(plain).use { stream ->
            ComObject.asked { found ->
                val id = ComObject.idOf(arena, shape)
                check(ask(core, "CreateRandomAccessStreamOverStream", stream.address, 0, id, found))
            }
        }
    }

    private fun textOf(value: String): MemorySegment = Arena.ofConfined().use { arena ->
        val characters = arena.allocateFrom(value, Charsets.UTF_16LE)
        val found = arena.allocate(ValueLayout.ADDRESS)
        check(ask(base, "WindowsCreateString", characters, value.length, found)) { "Windows takes no text" }
        found.get(ValueLayout.ADDRESS, 0L)
    }

    private fun ask(library: SymbolLookup, name: String, vararg arguments: Any): Boolean =
        Foreign.integer(symbol(library, name), arguments.toList()) >= 0

    private fun symbol(library: SymbolLookup, name: String): MemorySegment = library.find(name).orElseThrow()
}
