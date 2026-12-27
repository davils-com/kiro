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

private const val MAX_PATH: Int = 260

private const val WIDE: Long = 2

private const val SEARCH_SYSTEM: Int = 0x0000_0800

private const val EXTENSION: String = ".dll"

@DavilsPlatformBinding
internal object SystemDirectory {
    val isWindows: Boolean = "Windows" in System.getProperty("os.name")

    private val kernel: SymbolLookup by lazy { SymbolLookup.libraryLookup("kernel32.dll", Arena.global()) }

    private val directory: String by lazy { Arena.ofConfined().use(::read) }

    fun open(name: String): SymbolLookup {
        val path = pathOf(directory, name)
        val module = Arena.ofConfined().use { arena ->
            val wide = arena.allocateFrom(path, Charsets.UTF_16LE)
            Foreign.pointer(function("LoadLibraryExW"), listOf(wide, MemorySegment.NULL, SEARCH_SYSTEM))
        }
        require(module.address() != 0L) { "The system directory of Windows has no such library" }
        return SymbolLookup.libraryLookup(path, Arena.global())
    }

    fun isBare(name: String): Boolean = name.none { char -> char in """\/:""" }

    fun pathOf(directory: String, name: String): String {
        require(isBare(name) && name.any { char -> char != '.' }) { "A library of the system is named without a path" }
        val file = name.takeIf { '.' in name } ?: "$name$EXTENSION"
        return "${directory.trimEnd('\\')}\\$file"
    }

    override fun toString(): String = "SystemDirectory"

    private fun read(arena: Arena): String {
        val text = arena.allocate(MAX_PATH * WIDE, ValueLayout.JAVA_CHAR.byteAlignment())
        val length = Foreign.integer(function("GetSystemDirectoryW"), listOf(text, MAX_PATH))
        check(length in 1 until MAX_PATH) { "Windows does not tell its system directory" }
        return text.getString(0, Charsets.UTF_16LE)
    }

    private fun function(name: String): MemorySegment = kernel.find(name).orElseThrow()
}
