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

package com.davils.kiro.ui.window.notification.foreign.internal

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemoryLayout
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.lang.invoke.MethodHandles
import java.lang.invoke.MethodType
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass
import java.lang.invoke.MethodHandle as ForeignHandle

@DavilsPlatformBinding
internal object Foreign {
    private val handles: MutableMap<Pair<MemorySegment, FunctionDescriptor>, ForeignHandle> = ConcurrentHashMap()

    private val layouts: Map<KClass<*>, MemoryLayout> =
        mapOf(Int::class to ValueLayout.JAVA_INT, Long::class to ValueLayout.JAVA_LONG)

    private val objects: Class<*> = emptyArray<Any?>().javaClass

    private val calling: ForeignHandle = MethodHandles.lookup().findVirtual(
        ForeignCallback::class.java,
        "call",
        MethodType.methodType(Any::class.java, objects),
    )

    val isAllowed: Boolean get() = Foreign::class.java.module.isNativeAccessEnabled

    fun library(name: String): SymbolLookup = SymbolLookup.libraryLookup(name, Arena.global())

    fun run(function: MemorySegment, arguments: List<Any>) {
        val descriptor = descriptorOf(arguments.map(::layoutOf))
        val _ = invoked(function = function, descriptor = descriptor, arguments = arguments)
    }

    fun integer(function: MemorySegment, arguments: List<Any>): Int =
        result(function = function, layout = ValueLayout.JAVA_INT, arguments = arguments)

    fun long(function: MemorySegment, arguments: List<Any>): Long =
        result(function = function, layout = ValueLayout.JAVA_LONG, arguments = arguments)

    fun pointer(function: MemorySegment, arguments: List<Any>): MemorySegment =
        result(function = function, layout = ValueLayout.ADDRESS, arguments = arguments)

    fun callback(parameters: List<MemoryLayout>, result: MemoryLayout? = null, action: ForeignCallback): MemorySegment {
        val inner = descriptorOf(parameters)
        val descriptor = result?.let(inner::changeReturnLayout) ?: inner
        val collecting = calling.bindTo(action).asCollector(objects, parameters.size)
        val handle = collecting.asType(descriptor.toMethodType())
        return Linker.nativeLinker().upcallStub(handle, descriptor, Arena.global())
    }

    private inline fun <reified T : Any> result(
        function: MemorySegment,
        layout: MemoryLayout,
        arguments: List<Any>,
    ): T {
        val descriptor = descriptorOf(arguments.map(::layoutOf)).changeReturnLayout(layout)
        val value = invoked(function = function, descriptor = descriptor, arguments = arguments)
        return checkNotNull(value as? T) { "A native function returned another type" }
    }

    private fun invoked(function: MemorySegment, descriptor: FunctionDescriptor, arguments: List<Any>): Any? {
        val handle = handles.computeIfAbsent(function to descriptor) {
            Linker.nativeLinker().downcallHandle(function, descriptor)
        }
        return handle.invokeWithArguments(arguments)
    }

    private fun descriptorOf(parameters: List<MemoryLayout>): FunctionDescriptor =
        parameters.fold(FunctionDescriptor.ofVoid()) { found, layout -> found.appendArgumentLayouts(layout) }

    private fun layoutOf(argument: Any): MemoryLayout = layouts[argument::class] ?: ValueLayout.ADDRESS
}
