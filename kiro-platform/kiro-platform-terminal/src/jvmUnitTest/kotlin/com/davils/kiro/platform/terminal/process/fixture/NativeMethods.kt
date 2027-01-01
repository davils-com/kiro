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

package com.davils.kiro.platform.terminal.process.fixture

import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout.ADDRESS
import java.lang.foreign.ValueLayout.JAVA_INT
import java.lang.foreign.ValueLayout.JAVA_LONG
import java.lang.invoke.MethodHandles
import java.lang.reflect.Method
import java.util.Optional

private val LAYOUTS = mapOf(
    Int::class.javaPrimitiveType to JAVA_INT,
    Long::class.javaPrimitiveType to JAVA_LONG,
    MemorySegment::class.java to ADDRESS,
)

internal class NativeMethods(private val target: Any) : SymbolLookup {
    override fun find(name: String): Optional<MemorySegment> {
        val method = target.javaClass.methods.firstOrNull { found -> found.name == name }
        return Optional.ofNullable(method?.let(::stubOf))
    }

    private fun stubOf(method: Method): MemorySegment {
        val parameters = method.parameterTypes.map { type -> checkNotNull(LAYOUTS[type]) }
        val result = LAYOUTS[method.returnType]
        val empty = result?.let { layout -> FunctionDescriptor.of(layout) } ?: FunctionDescriptor.ofVoid()
        val shape = parameters.fold(empty) { shape, parameter -> shape.appendArgumentLayouts(parameter) }
        val handle = MethodHandles.lookup().unreflect(method)
        return Linker.nativeLinker().upcallStub(handle.bindTo(target), shape, Arena.global())
    }
}
