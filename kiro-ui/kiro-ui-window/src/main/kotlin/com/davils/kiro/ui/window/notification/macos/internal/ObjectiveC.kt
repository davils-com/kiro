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

package com.davils.kiro.ui.window.notification.macos.internal

import com.davils.kiro.ui.window.notification.foreign.internal.Foreign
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

@DavilsPlatformBinding
internal object ObjectiveC {
    private val runtime: SymbolLookup by lazy { Foreign.library("/usr/lib/libobjc.A.dylib") }
    private val system: SymbolLookup by lazy { Foreign.library("/usr/lib/libSystem.B.dylib") }
    private val send: MemorySegment by lazy { symbol("objc_msgSend") }

    fun type(name: String): MemorySegment = named(function = "objc_getClass", name = name)

    fun ask(receiver: MemorySegment, message: String, vararg arguments: Any): MemorySegment =
        Foreign.pointer(send, listOf(receiver, selector(message)) + arguments)

    fun number(receiver: MemorySegment, message: String): Long = Foreign.long(
        function = send,
        arguments = listOf(receiver, selector(message)),
    )

    fun tell(receiver: MemorySegment, message: String, vararg arguments: Any) {
        Foreign.run(send, listOf(receiver, selector(message)) + arguments)
    }

    fun string(text: String): MemorySegment = Arena.ofConfined().use { arena ->
        val characters = arena.allocateFrom(text, Charsets.UTF_16LE)
        ask(type("NSString"), "stringWithCharacters:length:", characters, text.length.toLong())
    }

    fun text(string: MemorySegment): String? {
        val characters = string.takeUnless(::isNil)?.let { found -> ask(found, "UTF8String") }
        return characters?.takeUnless(::isNil)?.run { reinterpret(Long.MAX_VALUE).getString(0) }
    }

    fun array(objects: List<MemorySegment>): MemorySegment {
        val array = ask(type("NSMutableArray"), "array")
        objects.forEach { item -> tell(array, "addObject:", item) }
        return array
    }

    fun <T> pooled(call: () -> T): T {
        val pool = Foreign.pointer(symbol("objc_autoreleasePoolPush"), emptyList())
        try {
            return call()
        } finally {
            Foreign.run(symbol("objc_autoreleasePoolPop"), listOf(pool))
        }
    }

    fun block(invoke: MemorySegment): MemorySegment {
        val descriptor = Arena.global().allocate(DESCRIPTOR_SIZE, WORD)
        descriptor.set(ValueLayout.JAVA_LONG, WORD, BLOCK_SIZE)
        val block = Arena.global().allocate(BLOCK_SIZE, WORD)
        block.set(ValueLayout.ADDRESS, 0, system.find("_NSConcreteGlobalBlock").orElseThrow())
        block.set(ValueLayout.JAVA_INT, BLOCK_FLAGS_OFFSET, GLOBAL_BLOCK)
        block.set(ValueLayout.ADDRESS, BLOCK_INVOKE_OFFSET, invoke)
        block.set(ValueLayout.ADDRESS, BLOCK_DESCRIPTOR_OFFSET, descriptor)
        return block
    }

    fun run(block: MemorySegment, vararg arguments: Any) {
        val invoke = block.reinterpret(BLOCK_SIZE).get(ValueLayout.ADDRESS, BLOCK_INVOKE_OFFSET)
        Foreign.run(invoke, listOf(block) + arguments)
    }

    fun subclass(name: String, types: String, methods: Map<String, MemorySegment>): MemorySegment =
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

    private fun selector(name: String): MemorySegment = named(function = "sel_registerName", name = name)

    private fun isNil(instance: MemorySegment): Boolean = instance.address() == 0L

    private fun named(function: String, name: String): MemorySegment = Arena.ofConfined().use { arena ->
        Foreign.pointer(symbol(function), listOf(arena.allocateFrom(name)))
    }

    private fun symbol(name: String): MemorySegment = runtime.find(name).orElseThrow()
}
