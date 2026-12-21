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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val SUCCESS: Int = 0

private const val NOT_FOUND: Int = 2

private const val TYPES: Int = 0x0000_001E

private const val VIEW_64: Int = 0x0001_0000

/**
 * The registry of Windows through `advapi32.dll`: `RegGetValueW`, `RegSetKeyValueW` and `RegDeleteKeyValueW`.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object WindowsRegistry : Registry {
    private val advapi: SymbolLookup by lazy { Foreign.library("advapi32.dll") }

    override fun read(root: RegistryRoot, key: String, name: String): RegistryValue? {
        RegistryFormat.check(key = key, name = name)
        return Arena.ofConfined().use { arena -> readIn(arena = arena, root = root, key = key, name = name) }
    }

    override fun write(key: String, name: String, value: RegistryValue) {
        RegistryFormat.check(key = key, name = name)
        val [type, bytes] = RegistryFormat.encoded(value)
        val status = Arena.ofConfined().use { arena ->
            val data = arena.allocate(maxOf(a = bytes.size, b = 1).toLong()).copyFrom(MemorySegment.ofArray(bytes))
            val arguments = listOf(currentUser(), arena.wide(key), arena.wide(name), type, data, bytes.size)
            Foreign.integer(function("RegSetKeyValueW"), arguments)
        }
        check(status == SUCCESS) { "The registry refused to write a value" }
    }

    override fun delete(key: String, name: String): Boolean {
        RegistryFormat.check(key = key, name = name)
        val status = Arena.ofConfined().use { arena ->
            Foreign.integer(function("RegDeleteKeyValueW"), listOf(currentUser(), arena.wide(key), arena.wide(name)))
        }
        check(status == SUCCESS || status == NOT_FOUND) { "The registry refused to delete a value" }
        return status == SUCCESS
    }

    private fun readIn(arena: Arena, root: RegistryRoot, key: String, name: String): RegistryValue? {
        val type = arena.allocate(ValueLayout.JAVA_INT)
        val size = arena.allocate(ValueLayout.JAVA_INT)
        size.set(ValueLayout.JAVA_INT, 0, RegistryFormat.MAX_DATA)
        val data = arena.allocate(RegistryFormat.MAX_DATA.toLong())
        val arguments = listOf(rootOf(root), arena.wide(key), arena.wide(name), TYPES or VIEW_64, type, data, size)
        val status = Foreign.integer(function("RegGetValueW"), arguments)
        if (status == NOT_FOUND) return null
        check(status == SUCCESS) { "The registry refused to read a value" }
        val length = size.get(ValueLayout.JAVA_INT, 0).toLong()
        val bytes = data.asSlice(0, length).toArray(ValueLayout.JAVA_BYTE)
        return RegistryFormat.decoded(type.get(ValueLayout.JAVA_INT, 0), bytes)
    }

    private fun currentUser(): MemorySegment = rootOf(RegistryRoot.CurrentUser)

    private fun rootOf(root: RegistryRoot): MemorySegment = MemorySegment.ofAddress(root.handle.toLong())

    private fun Arena.wide(text: String): MemorySegment = allocateFrom(text, Charsets.UTF_16LE)

    private fun function(name: String): MemorySegment = advapi.find(name).orElseThrow()
}
