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

package com.davils.kiro.application.addon.secret.keychain.macos.internal

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val UTF_8: Int = 0x08000100

private const val LIBRARY: String = "/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation"

@DavilsPlatformBinding
internal object CoreFoundation {
    private val library: SymbolLookup by lazy { Foreign.library(LIBRARY) }

    val yes: MemorySegment by lazy { constant(library, "kCFBooleanTrue") }

    val no: MemorySegment by lazy { constant(library, "kCFBooleanFalse") }

    fun constant(symbols: SymbolLookup, name: String): MemorySegment {
        val address = symbols.find(name).orElseThrow()
        return address.reinterpret(ValueLayout.ADDRESS.byteSize()).get(ValueLayout.ADDRESS, 0)
    }

    fun string(text: String): MemorySegment = Arena.ofConfined().use { arena ->
        val arguments = listOf(MemorySegment.NULL, arena.allocateFrom(text), UTF_8)
        Foreign.pointer(symbol("CFStringCreateWithCString"), arguments)
    }

    fun data(bytes: ByteArray): MemorySegment = Arena.ofConfined().use { arena ->
        val copy = arena.allocate(bytes.size.toLong()).copyFrom(MemorySegment.ofArray(bytes))
        val data = Foreign.pointer(symbol("CFDataCreate"), listOf(MemorySegment.NULL, copy, bytes.size.toLong()))
        copy.fill(0)
        data
    }

    fun dictionary(entries: Map<MemorySegment, MemorySegment>): MemorySegment {
        val keys = symbol("kCFTypeDictionaryKeyCallBacks")
        val values = symbol("kCFTypeDictionaryValueCallBacks")
        val created = listOf(MemorySegment.NULL, entries.size.toLong(), keys, values)
        val dictionary = Foreign.pointer(symbol("CFDictionaryCreateMutable"), created)
        entries.forEach { [key, value] ->
            Foreign.run(symbol("CFDictionarySetValue"), listOf(dictionary, key, value))
        }
        return dictionary
    }

    fun taken(data: MemorySegment): ByteArray {
        val content = contentOf(data)
        val bytes = content.toArray(ValueLayout.JAVA_BYTE)
        wipe(data)
        return bytes
    }

    fun wipe(data: MemorySegment) {
        contentOf(data).fill(0)
    }

    fun release(instance: MemorySegment) {
        Foreign.run(symbol("CFRelease"), listOf(instance))
    }

    private fun contentOf(data: MemorySegment): MemorySegment {
        val length = Foreign.long(symbol("CFDataGetLength"), listOf(data))
        return Foreign.pointer(symbol("CFDataGetBytePtr"), listOf(data)).reinterpret(length)
    }

    private fun symbol(name: String): MemorySegment = library.find(name).orElseThrow()
}
