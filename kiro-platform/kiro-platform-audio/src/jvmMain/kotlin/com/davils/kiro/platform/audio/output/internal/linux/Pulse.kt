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

package com.davils.kiro.platform.audio.output.internal.linux

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup

@OptIn(DavilsInternal::class)
@DavilsPlatformBinding
internal object Pulse {
    private val library: SymbolLookup by lazy { Foreign.library("libpulse.so.0") }

    fun pointer(function: String, vararg arguments: Any): MemorySegment =
        Foreign.pointer(symbol(function), arguments.asList())

    fun integer(function: String, vararg arguments: Any): Int = Foreign.integer(symbol(function), arguments.asList())

    fun long(function: String, vararg arguments: Any): Long = Foreign.long(symbol(function), arguments.asList())

    fun run(function: String, vararg arguments: Any) {
        Foreign.run(symbol(function), arguments.asList())
    }

    private fun symbol(name: String): MemorySegment = library.find(name).orElseThrow()
}
