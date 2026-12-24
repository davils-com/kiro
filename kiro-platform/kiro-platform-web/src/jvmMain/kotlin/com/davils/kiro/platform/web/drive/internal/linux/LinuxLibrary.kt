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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup

@DavilsPlatformBinding
internal object LinuxLibrary {
    private val lookup: SymbolLookup by lazy { Linker.nativeLinker().defaultLookup() }

    fun <T> named(name: String, action: (MemorySegment) -> T): T =
        Arena.ofConfined().use { arena -> action(arena.allocateFrom(name)) }

    fun integer(function: String, vararg arguments: Any): Int = Foreign.integer(find(function), arguments.toList())

    fun long(function: String, vararg arguments: Any): Long = Foreign.long(find(function), arguments.toList())

    fun pointer(function: String, vararg arguments: Any): MemorySegment =
        Foreign.pointer(find(function), arguments.toList())

    private fun find(name: String): MemorySegment = lookup.find(name).orElseThrow()
}
