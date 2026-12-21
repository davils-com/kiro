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
import java.lang.foreign.ValueLayout

private const val BLOCK_SIZE: Long = 32

private const val BLOCK_FLAGS_OFFSET: Long = 8

private const val BLOCK_INVOKE_OFFSET: Long = 16

private const val BLOCK_DESCRIPTOR_OFFSET: Long = 24

private const val DESCRIPTOR_SIZE: Long = 16

private const val WORD: Long = 8

private const val GLOBAL_BLOCK: Int = 0x10000000

private const val BOOL_MASK: Int = 0xFF

/**
 * The runtime of Objective-C on macOS: classes, messages, strings, autorelease pools and blocks.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object ObjectiveC {
    private val runtime: SymbolLookup by lazy { Foreign.library("/usr/lib/libobjc.A.dylib") }
    private val system: SymbolLookup by lazy { Foreign.library("/usr/lib/libSystem.B.dylib") }
    private val send: MemorySegment by lazy { symbol("objc_msgSend") }

    /**
     * Finds a class by its name.
     *
     * @param name the name of the class.
     * @return the class, or a null pointer if there is none.
     * @since 1.0.0
     */
    public fun type(name: String): MemorySegment = named(function = "objc_getClass", name = name)

    /**
     * Sends a message that answers with an object or a pointer.
     *
     * @param receiver the object or the class.
     * @param message the selector.
     * @param arguments the arguments.
     * @return the answer.
     * @since 1.0.0
     */
    public fun ask(receiver: MemorySegment, message: String, vararg arguments: Any): MemorySegment =
        Foreign.pointer(send, listOf(receiver, selector(message)) + arguments)

    /**
     * Sends a message that answers with an integer of 64 bits.
     *
     * @param receiver the object or the class.
     * @param message the selector.
     * @return the answer.
     * @since 1.0.0
     */
    public fun number(receiver: MemorySegment, message: String): Long = Foreign.long(
        function = send,
        arguments = listOf(receiver, selector(message)),
    )

    /**
     * Sends a message that answers with a `BOOL`.
     *
     * @param receiver the object or the class.
     * @param message the selector.
     * @param arguments the arguments.
     * @return the answer.
     * @since 1.0.0
     */
    public fun flag(receiver: MemorySegment, message: String, vararg arguments: Any): Boolean {
        val answer = Foreign.integer(send, listOf(receiver, selector(message)) + arguments)
        return answer and BOOL_MASK != 0
    }

    /**
     * Sends a message without an answer.
     *
     * @param receiver the object or the class.
     * @param message the selector.
     * @param arguments the arguments.
     * @since 1.0.0
     */
    public fun tell(receiver: MemorySegment, message: String, vararg arguments: Any) {
        Foreign.run(send, listOf(receiver, selector(message)) + arguments)
    }

    /**
     * Creates an autoreleased `NSString`.
     *
     * @param text the text.
     * @return the string.
     * @since 1.0.0
     */
    public fun string(text: String): MemorySegment = Arena.ofConfined().use { arena ->
        val characters = arena.allocateFrom(text, Charsets.UTF_16LE)
        ask(type("NSString"), "stringWithCharacters:length:", characters, text.length.toLong())
    }

    /**
     * Reads an `NSString`.
     *
     * @param string the string, or a null pointer.
     * @return the text, or `null` for a null pointer.
     * @since 1.0.0
     */
    public fun text(string: MemorySegment): String? {
        val characters = string.takeUnless(::isNil)?.let { found -> ask(found, "UTF8String") }
        return characters?.takeUnless(::isNil)?.run { reinterpret(Long.MAX_VALUE).getString(0) }
    }

    /**
     * Creates an autoreleased `NSMutableArray`.
     *
     * @param objects the elements.
     * @return the array.
     * @since 1.0.0
     */
    public fun array(objects: List<MemorySegment>): MemorySegment {
        val array = ask(type("NSMutableArray"), "array")
        objects.forEach { item -> tell(array, "addObject:", item) }
        return array
    }

    /**
     * Runs a call inside an autorelease pool, which is drained afterwards even if the call throws.
     *
     * @param T the type of the result.
     * @param call the call.
     * @return what the call returned.
     * @since 1.0.0
     */
    public fun <T> pooled(call: () -> T): T {
        val pool = Foreign.pointer(symbol("objc_autoreleasePoolPush"), emptyList())
        try {
            return call()
        } finally {
            Foreign.run(symbol("objc_autoreleasePoolPop"), listOf(pool))
        }
    }

    /**
     * Creates a global block without captures that lives as long as the process.
     *
     * @param invoke the function the block calls, whose first argument is the block.
     * @return the block.
     * @since 1.0.0
     */
    public fun block(invoke: MemorySegment): MemorySegment {
        val descriptor = Arena.global().allocate(DESCRIPTOR_SIZE, WORD)
        descriptor.set(ValueLayout.JAVA_LONG, WORD, BLOCK_SIZE)
        val block = Arena.global().allocate(BLOCK_SIZE, WORD)
        block.set(ValueLayout.ADDRESS, 0, system.find("_NSConcreteGlobalBlock").orElseThrow())
        block.set(ValueLayout.JAVA_INT, BLOCK_FLAGS_OFFSET, GLOBAL_BLOCK)
        block.set(ValueLayout.ADDRESS, BLOCK_INVOKE_OFFSET, invoke)
        block.set(ValueLayout.ADDRESS, BLOCK_DESCRIPTOR_OFFSET, descriptor)
        return block
    }

    /**
     * Calls a block without a result.
     *
     * @param block the block.
     * @param arguments its arguments after the block itself.
     * @since 1.0.0
     */
    public fun run(block: MemorySegment, vararg arguments: Any) {
        val invoke = block.reinterpret(BLOCK_SIZE).get(ValueLayout.ADDRESS, BLOCK_INVOKE_OFFSET)
        Foreign.run(invoke, listOf(block) + arguments)
    }

    /**
     * Creates and registers a subclass of `NSObject`.
     *
     * @param name the name of the class, unique in the process.
     * @param types the type encoding of every method.
     * @param methods the implementations by their selector.
     * @return the class.
     * @since 1.0.0
     */
    public fun subclass(name: String, types: String, methods: Map<String, MemorySegment>): MemorySegment =
        Arena.ofConfined().use { arena ->
            val parent = listOf(type("NSObject"), arena.allocateFrom(name), 0L)
            val created = Foreign.pointer(symbol("objc_allocateClassPair"), parent)
            methods.forEach { [message, method] ->
                val arguments = listOf(created, selector(message), method, arena.allocateFrom(types))
                val _ = Foreign.integer(symbol("class_addMethod"), arguments)
            }
            Foreign.run(symbol("objc_registerClassPair"), listOf(created))
            created
        }

    /**
     * Finds or registers a selector.
     *
     * @param name the name of the selector.
     * @return the selector.
     * @since 1.0.0
     */
    public fun selector(name: String): MemorySegment = named(function = "sel_registerName", name = name)

    /**
     * Tells whether a pointer is `nil`.
     *
     * @param instance the pointer.
     * @return whether it points nowhere.
     * @since 1.0.0
     */
    public fun isNil(instance: MemorySegment): Boolean = instance.address() == 0L

    private fun named(function: String, name: String): MemorySegment = Arena.ofConfined().use { arena ->
        Foreign.pointer(symbol(function), listOf(arena.allocateFrom(name)))
    }

    private fun symbol(name: String): MemorySegment = runtime.find(name).orElseThrow()
}
