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

package com.davils.kiro.platform.foreign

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

/**
 * Calls native functions through the foreign function API of the JDK. Integers are passed as `Int` or `Long`, every
 * other argument as a pointer.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object Foreign {
    private val handles: MutableMap<Pair<MemorySegment, FunctionDescriptor>, ForeignHandle> = ConcurrentHashMap()

    private val layouts: Map<KClass<*>, MemoryLayout> =
        mapOf(
            Byte::class to ValueLayout.JAVA_BYTE,
            Short::class to ValueLayout.JAVA_SHORT,
            Int::class to ValueLayout.JAVA_INT,
            Long::class to ValueLayout.JAVA_LONG,
            Double::class to ValueLayout.JAVA_DOUBLE,
        )

    private val failure: String = "GetLastError".takeIf { "Windows" in System.getProperty("os.name") } ?: "errno"

    private val errorOffset: Long =
        Linker.Option.captureStateLayout().byteOffset(MemoryLayout.PathElement.groupElement(failure))

    private val objects: Class<*> = emptyArray<Any?>().javaClass

    private val calling: ForeignHandle = MethodHandles.lookup().findVirtual(
        ForeignCallback::class.java,
        "call",
        MethodType.methodType(Any::class.java, objects),
    )

    /**
     * Whether the JVM runs with `--enable-native-access` for this module.
     *
     * @since 1.0.0
     */
    public val isAllowed: Boolean get() = Foreign::class.java.module.isNativeAccessEnabled

    /**
     * Opens a native library for as long as the process runs.
     *
     * @param name the name or the path of the library.
     * @return its symbols.
     * @throws IllegalArgumentException if there is no such library.
     * @since 1.0.0
     */
    public fun library(name: String): SymbolLookup = SymbolLookup.libraryLookup(name, Arena.global())

    /**
     * Calls a function without a result.
     *
     * @param function the address of the function.
     * @param arguments its arguments.
     * @since 1.0.0
     */
    public fun run(function: MemorySegment, arguments: List<Any>) {
        val descriptor = descriptorOf(arguments.map(::layoutOf))
        val _ = invoked(function = function, descriptor = descriptor, arguments = arguments)
    }

    /**
     * Calls a function that returns an integer of 32 bits.
     *
     * @param function the address of the function.
     * @param arguments its arguments.
     * @return the result.
     * @since 1.0.0
     */
    public fun integer(function: MemorySegment, arguments: List<Any>): Int =
        result(function = function, layout = ValueLayout.JAVA_INT, arguments = arguments)

    /**
     * Calls a function that returns an integer of 64 bits.
     *
     * @param function the address of the function.
     * @param arguments its arguments.
     * @return the result.
     * @since 1.0.0
     */
    public fun long(function: MemorySegment, arguments: List<Any>): Long =
        result(function = function, layout = ValueLayout.JAVA_LONG, arguments = arguments)

    /**
     * Calls a function that returns a pointer.
     *
     * @param function the address of the function.
     * @param arguments its arguments.
     * @return the result.
     * @since 1.0.0
     */
    public fun pointer(function: MemorySegment, arguments: List<Any>): MemorySegment =
        result(function = function, layout = ValueLayout.ADDRESS, arguments = arguments)

    /**
     * Calls a function that returns an integer of 32 bits and reads why it failed in the same step, before anything
     * else on the thread overwrites it.
     *
     * @param function the address of the function.
     * @param arguments its arguments.
     * @return the result, and the last error of Windows or the `errno` of another system.
     * @since 1.0.0
     */
    public fun checked(function: MemorySegment, arguments: List<Any>): ForeignResult {
        val inner = descriptorOf(arguments.map(::layoutOf))
        val descriptor = inner.changeReturnLayout(ValueLayout.JAVA_INT)
        val capturing = Linker.Option.captureCallState(failure)
        val handle = Linker.nativeLinker().downcallHandle(function, descriptor, capturing)
        return Arena.ofConfined().use { arena ->
            val state = arena.allocate(Linker.Option.captureStateLayout())
            val value = handle.invokeWithArguments(listOf(state) + arguments)
            ForeignResult(
                value = checkNotNull(value as? Int) { "A native function returned another type" },
                error = state.get(ValueLayout.JAVA_INT, errorOffset),
            )
        }
    }

    /**
     * Makes a function of Kiro callable by native code for as long as the process runs.
     *
     * @param parameters the layouts of the arguments.
     * @param result the layout of the result, or `null` for none.
     * @param action the function.
     * @return the address native code calls.
     * @since 1.0.0
     */
    public fun callback(
        parameters: List<MemoryLayout>,
        result: MemoryLayout? = null,
        action: ForeignCallback,
    ): MemorySegment {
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
