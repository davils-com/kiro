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

package com.davils.kiro.ui.window.notification.windows.internal

import com.davils.kiro.ui.window.notification.foreign.internal.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.util.UUID

private const val POINTER: Long = 8

private const val QUERY_INTERFACE: Int = 0

private const val RELEASE: Int = 2

private const val CURRENT_USER: Int = 0x80000001.toInt()

private const val REGISTRY_TEXT: Int = 1

@DavilsPlatformBinding
internal object WindowsRuntime {
    private val combase: SymbolLookup by lazy { Foreign.library("combase.dll") }
    private val advapi: SymbolLookup by lazy { Foreign.library("advapi32.dll") }

    fun enter(): MemorySegment = taken { cookie -> combase("CoIncrementMTAUsage", cookie) }

    fun leave(cookie: MemorySegment) {
        val _ = combase("CoDecrementMTAUsage", cookie)
    }

    fun <T> string(text: String, use: (MemorySegment) -> T): T {
        val string = taken { target ->
            combase("WindowsCreateString", allocateFrom(text, Charsets.UTF_16LE), text.length, target)
        }
        try {
            return use(string)
        } finally {
            val _ = combase("WindowsDeleteString", string)
        }
    }

    fun <T> factory(type: String, iid: UUID, use: (MemorySegment) -> T): T = string(type) { name ->
        using(taken { target -> combase("RoGetActivationFactory", name, idOf(iid), target) }, use)
    }

    fun <T> instance(type: String, use: (MemorySegment) -> T): T = string(type) { name ->
        using(taken { target -> combase("RoActivateInstance", name, target) }, use)
    }

    fun <T> cast(instance: MemorySegment, iid: UUID, use: (MemorySegment) -> T): T =
        using(taken { target -> invoke(instance, QUERY_INTERFACE, listOf(idOf(iid), target)) }, use)

    fun call(instance: MemorySegment, slot: Int, vararg arguments: Any) {
        succeed(invoke(instance, slot, arguments.asList()))
    }

    fun result(instance: MemorySegment, slot: Int, vararg arguments: Any): MemorySegment =
        taken { target -> invoke(instance, slot, arguments.asList() + target) }

    fun number(instance: MemorySegment, slot: Int): Int = Arena.ofConfined().use { arena ->
        val target = arena.allocate(ValueLayout.JAVA_INT)
        succeed(invoke(instance, slot, listOf(target)))
        target.get(ValueLayout.JAVA_INT, 0)
    }

    fun text(instance: MemorySegment, slot: Int): String {
        val string = result(instance, slot)
        try {
            return charactersOf(string)
        } finally {
            val _ = combase("WindowsDeleteString", string)
        }
    }

    fun <T> using(instance: MemorySegment, use: (MemorySegment) -> T): T = try {
        use(instance)
    } finally {
        val _ = invoke(instance, RELEASE, emptyList())
    }

    fun register(key: String, name: String, value: String) {
        val status = Arena.ofConfined().use { arena ->
            val data = arena.allocateFrom(value, Charsets.UTF_16LE)
            val arguments = listOf(
                MemorySegment.ofAddress(CURRENT_USER.toLong()),
                arena.allocateFrom(key, Charsets.UTF_16LE),
                arena.allocateFrom(name, Charsets.UTF_16LE),
                REGISTRY_TEXT,
                data,
                data.byteSize().toInt(),
            )
            Foreign.integer(advapi.find("RegSetKeyValueW").orElseThrow(), arguments)
        }
        check(status == 0) { "The registry refused a value" }
    }

    private fun charactersOf(string: MemorySegment): String = Arena.ofConfined().use { arena ->
        val length = arena.allocate(ValueLayout.JAVA_INT)
        val function = combase.find("WindowsGetStringRawBuffer").orElseThrow()
        val buffer = Foreign.pointer(function, listOf(string, length))
        val size = length.get(ValueLayout.JAVA_INT, 0).toLong() * Char.SIZE_BYTES
        val bytes = buffer.reinterpret(size).toArray(ValueLayout.JAVA_BYTE)
        bytes.toString(Charsets.UTF_16LE)
    }

    private fun taken(call: Arena.(MemorySegment) -> Int): MemorySegment = Arena.ofConfined().use { arena ->
        val target = arena.allocate(POINTER, POINTER)
        succeed(arena.call(target))
        target.get(ValueLayout.ADDRESS, 0)
    }

    private fun invoke(instance: MemorySegment, slot: Int, arguments: List<Any>): Int {
        val table = instance.reinterpret(POINTER).get(ValueLayout.ADDRESS, 0)
        val offset = slot * POINTER
        val function = table.reinterpret(offset + POINTER).get(ValueLayout.ADDRESS, offset)
        return Foreign.integer(function, listOf(instance) + arguments)
    }

    private fun combase(name: String, vararg arguments: Any): Int =
        Foreign.integer(combase.find(name).orElseThrow(), arguments.asList())

    private fun Arena.idOf(iid: UUID): MemorySegment {
        val bytes = Guid.bytesOf(iid)
        val segment = allocate(bytes.size.toLong(), POINTER)
        return segment.copyFrom(MemorySegment.ofArray(bytes))
    }

    private fun succeed(status: Int) {
        check(status >= 0) { "Windows refused a call with ${status.toHexString()}" }
    }
}
