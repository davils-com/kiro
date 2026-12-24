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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

/**
 * An object of the Component Object Model of Windows. Its methods are called by their place in its table.
 *
 * @property address the pointer to the object.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class ComObject private constructor(public val address: MemorySegment) {
    /**
     * Calls a method.
     *
     * @param method the place of the method in the table.
     * @param arguments its arguments after the object itself.
     * @throws IllegalStateException if the method failed.
     * @since 1.0.0
     */
    public fun call(method: Int, vararg arguments: Any) {
        val status = Foreign.integer(functionAt(method), listOf<Any>(address) + arguments)
        check(status >= 0) { "Windows failed with ${status.toHexString()}" }
    }

    /**
     * Calls a method whose last argument takes the object it returns.
     *
     * @param method the place of the method in the table.
     * @param arguments its arguments before the last one.
     * @return the object, which the caller closes.
     * @throws IllegalStateException if the method failed.
     * @since 1.0.0
     */
    public fun ask(method: Int, vararg arguments: Any): ComObject = asked { found -> call(method, *arguments, found) }

    /**
     * Uses the object and releases it afterwards, also when the use fails.
     *
     * @param T the type of what the block returns.
     * @param block what to do with the object.
     * @return what the block returned.
     * @since 1.0.0
     */
    public inline fun <T> use(block: (ComObject) -> T): T {
        try {
            return block(this)
        } finally {
            close()
        }
    }

    /**
     * Releases the object.
     *
     * @since 1.0.0
     */
    public fun close() {
        val _ = Foreign.integer(functionAt(RELEASE), listOf(address))
    }

    private fun functionAt(method: Int): MemorySegment {
        val size = ValueLayout.ADDRESS.byteSize()
        val table = address.reinterpret(size).get(ValueLayout.ADDRESS, 0L)
        return table.reinterpret((method + 1) * size).getAtIndex(ValueLayout.ADDRESS, method.toLong())
    }

    /**
     * Finds and creates objects.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val RELEASE: Int = 2
        private const val ID_SIZE: Long = 16L
        private const val EVERYWHERE: Int = 23
        private const val REST: Int = 3
        private val ole: SymbolLookup by lazy { Foreign.library("ole32") }

        private val isReady: Boolean by lazy {
            Arena.ofConfined().use { arena ->
                val cookie = arena.allocate(ValueLayout.ADDRESS)
                check(Foreign.integer(ole("CoIncrementMTAUsage"), listOf(cookie)) >= 0) { "Windows lends no objects" }
            }
            true
        }

        /**
         * Starts the Component Object Model for all threads of the process.
         *
         * @return whether it runs.
         * @throws IllegalStateException if Windows refused it.
         * @since 1.0.0
         */
        public fun prepare(): Boolean = isReady

        private fun ole(name: String): MemorySegment = ole.find(name).orElseThrow()

        /**
         * Takes an object that already counts one more owner.
         *
         * @param address the pointer to the object.
         * @return the object.
         * @since 1.0.0
         */
        public fun of(address: MemorySegment): ComObject = ComObject(address)

        /**
         * Receives an object through a pointer to a pointer.
         *
         * @param block calls a function with the memory for the pointer.
         * @return the object, which the caller closes.
         * @throws IllegalStateException if the function gave none.
         * @since 1.0.0
         */
        public fun asked(block: (MemorySegment) -> Unit): ComObject = Arena.ofConfined().use { arena ->
            val found = arena.allocate(ValueLayout.ADDRESS)
            block(found)
            val address = found.get(ValueLayout.ADDRESS, 0L)
            check(address.address() != 0L) { "Windows lends no object" }
            ComObject(address)
        }

        /**
         * Creates an object of a class Windows knows.
         *
         * @param kind the identifier of the class.
         * @param shape the identifier of the interface.
         * @return the object, which the caller closes.
         * @throws IllegalStateException if Windows knows no such class.
         * @since 1.0.0
         */
        public fun create(kind: String, shape: String): ComObject = Arena.ofConfined().use { arena ->
            check(prepare()) { "Windows lends no objects" }
            asked { found ->
                val asked = listOf(idOf(arena, kind), MemorySegment.NULL, EVERYWHERE, idOf(arena, shape), found)
                val status = Foreign.integer(ole("CoCreateInstance"), asked)
                check(status >= 0) { "Windows lends no object: ${status.toHexString()}" }
            }
        }

        /**
         * Writes an identifier as Windows reads it.
         *
         * @param arena where the memory comes from.
         * @param text the identifier with its dashes and without braces.
         * @return the memory.
         * @since 1.0.0
         */
        public fun idOf(arena: Arena, text: String): MemorySegment {
            val parts = text.split('-')
            val id = arena.allocate(ID_SIZE, Int.SIZE_BYTES.toLong())
            id.set(ValueLayout.JAVA_INT, 0L, parts[0].hexToInt())
            id.set(ValueLayout.JAVA_SHORT, Int.SIZE_BYTES.toLong(), parts[1].hexToShort())
            id.set(ValueLayout.JAVA_SHORT, (Int.SIZE_BYTES + Short.SIZE_BYTES).toLong(), parts[2].hexToShort())
            val rest = (parts[REST] + parts[REST + 1]).hexToByteArray()
            MemorySegment.copy(rest, 0, id, ValueLayout.JAVA_BYTE, Long.SIZE_BYTES.toLong(), rest.size)
            return id
        }

        /**
         * Frees memory Windows allocated for the caller.
         *
         * @param memory the memory.
         * @since 1.0.0
         */
        public fun free(memory: MemorySegment) {
            Foreign.run(ole("CoTaskMemFree"), listOf(memory))
        }

        /**
         * Frees what a `PROPVARIANT` holds.
         *
         * @param variant the variant.
         * @since 1.0.0
         */
        public fun clear(variant: MemorySegment) {
            val _ = Foreign.integer(ole("PropVariantClear"), listOf(variant))
        }
    }
}
