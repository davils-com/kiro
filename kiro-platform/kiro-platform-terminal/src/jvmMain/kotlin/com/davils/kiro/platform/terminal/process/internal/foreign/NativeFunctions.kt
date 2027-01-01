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

package com.davils.kiro.platform.terminal.process.internal.foreign

import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemoryLayout
import java.lang.foreign.SymbolLookup

internal class NativeFunctions(private val symbols: SymbolLookup) {
    private val linker: Linker = Linker.nativeLinker()

    fun of(name: String, result: MemoryLayout, vararg parameters: MemoryLayout): NativeCall =
        linked(name, FunctionDescriptor.of(result, *parameters))

    fun varied(name: String, fixed: Int, result: MemoryLayout, vararg parameters: MemoryLayout): NativeCall =
        linked(name, FunctionDescriptor.of(result, *parameters), Linker.Option.firstVariadicArg(fixed))

    fun watched(name: String, result: MemoryLayout, vararg parameters: MemoryLayout): NativeCall =
        linked(name, FunctionDescriptor.of(result, *parameters), Linker.Option.captureCallState(NativeError.NAME))

    fun silent(name: String, vararg parameters: MemoryLayout): NativeCall =
        linked(name, FunctionDescriptor.ofVoid(*parameters))

    private fun linked(name: String, shape: FunctionDescriptor, vararg options: Linker.Option): NativeCall =
        NativeCall(linker.downcallHandle(symbols.findOrThrow(name), shape, *options))
}
