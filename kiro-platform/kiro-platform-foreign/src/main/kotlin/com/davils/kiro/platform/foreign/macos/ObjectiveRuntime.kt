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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup

@DavilsPlatformBinding
internal object ObjectiveRuntime {
    private val library: SymbolLookup by lazy { Foreign.library("/usr/lib/libobjc.A.dylib") }

    fun symbol(name: String): MemorySegment = library.find(name).orElseThrow()

    fun named(function: String, name: String): MemorySegment = Arena.ofConfined().use { arena ->
        Foreign.pointer(symbol(function), listOf(arena.allocateFrom(name)))
    }
}
