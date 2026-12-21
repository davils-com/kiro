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

private const val UTF_8: Int = 0x08000100

private const val UTF_8_BYTES: Long = 4

private const val BYTE_MASK: Int = 0xFF

private const val LIBRARY: String = "/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation"

/**
 * Core Foundation on macOS: strings, data, dictionaries, constants and the release of what was created.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object CoreFoundation {
    private val library: SymbolLookup by lazy { Foreign.library(LIBRARY) }

    /**
     * `kCFBooleanTrue`.
     *
     * @since 1.0.0
     */
    public val yes: MemorySegment by lazy { constant(library, "kCFBooleanTrue") }

    /**
     * `kCFBooleanFalse`.
     *
     * @since 1.0.0
     */
    public val no: MemorySegment by lazy { constant(library, "kCFBooleanFalse") }

    /**
     * `kCFRunLoopDefaultMode`.
     *
     * @since 1.0.0
     */
    public val defaultMode: MemorySegment by lazy { constant(library, "kCFRunLoopDefaultMode") }

    /**
     * Reads a constant that a library exports as a pointer.
     *
     * @param symbols the library.
     * @param name the name of the constant.
     * @return the value of the constant.
     * @throws NoSuchElementException if the library has no such constant.
     * @since 1.0.0
     */
    public fun constant(symbols: SymbolLookup, name: String): MemorySegment {
        val address = symbols.find(name).orElseThrow()
        return address.reinterpret(ValueLayout.ADDRESS.byteSize()).get(ValueLayout.ADDRESS, 0)
    }

    /**
     * Creates a `CFString`, which the caller releases.
     *
     * @param text the text.
     * @return the string.
     * @since 1.0.0
     */
    public fun string(text: String): MemorySegment = Arena.ofConfined().use { arena ->
        val arguments = listOf(MemorySegment.NULL, arena.allocateFrom(text), UTF_8)
        Foreign.pointer(symbol("CFStringCreateWithCString"), arguments)
    }

    /**
     * Reads a `CFString` that is not released here, through `CFStringGetCString`.
     *
     * @param string the string, or a null pointer.
     * @param maxLength the most characters that are read; a longer string is refused.
     * @return the text, or `null` for a null pointer, another type or a string that is too long.
     * @since 1.0.0
     */
    public fun text(string: MemorySegment, maxLength: Int): String? {
        if (string.address() == 0L || !isOfType(string, "CFStringGetTypeID")) return null
        val length = Foreign.long(symbol("CFStringGetLength"), listOf(string))
        return length.takeIf { found -> found in 0..maxLength }?.let { found -> copied(string, found) }
    }

    /**
     * Reads the texts of a `CFArray` of `CFString` that is not released here.
     *
     * @param array the array, or a null pointer.
     * @param maxCount the most elements that are read.
     * @param maxLength the most characters of each element.
     * @return the texts, without elements of another type or that are too long, or `null` for a null pointer or
     * another type.
     * @since 1.0.0
     */
    public fun texts(array: MemorySegment, maxCount: Int, maxLength: Int): List<String>? {
        if (array.address() == 0L || !isOfType(array, "CFArrayGetTypeID")) return null
        val found = Foreign.long(symbol("CFArrayGetCount"), listOf(array))
        val count = found.coerceIn(minimumValue = 0L, maximumValue = maxCount.toLong())
        return (0 until count).mapNotNull { index ->
            val item = Foreign.pointer(symbol("CFArrayGetValueAtIndex"), listOf(array, index))
            text(item, maxLength)
        }
    }

    /**
     * Reads a constant of Core Foundation that is exported as a pointer, such as `kCFPreferencesAnyApplication`.
     *
     * @param name the name of the constant.
     * @return the value of the constant.
     * @throws NoSuchElementException if there is no such constant.
     * @since 1.0.0
     */
    public fun named(name: String): MemorySegment = constant(library, name)

    /**
     * Creates a `CFData`, which the caller releases; the copy in native memory is wiped at once.
     *
     * @param bytes the bytes.
     * @return the data.
     * @since 1.0.0
     */
    public fun data(bytes: ByteArray): MemorySegment = Arena.ofConfined().use { arena ->
        val copy = arena.allocate(bytes.size.toLong()).copyFrom(MemorySegment.ofArray(bytes))
        val data = Foreign.pointer(symbol("CFDataCreate"), listOf(MemorySegment.NULL, copy, bytes.size.toLong()))
        copy.fill(0)
        data
    }

    /**
     * Creates a mutable `CFDictionary` of Core Foundation types, which the caller releases.
     *
     * @param entries the values by their key.
     * @return the dictionary.
     * @since 1.0.0
     */
    public fun dictionary(entries: Map<MemorySegment, MemorySegment>): MemorySegment {
        val keys = symbol("kCFTypeDictionaryKeyCallBacks")
        val values = symbol("kCFTypeDictionaryValueCallBacks")
        val created = listOf(MemorySegment.NULL, entries.size.toLong(), keys, values)
        val dictionary = Foreign.pointer(symbol("CFDictionaryCreateMutable"), created)
        entries.forEach { [key, value] ->
            Foreign.run(symbol("CFDictionarySetValue"), listOf(dictionary, key, value))
        }
        return dictionary
    }

    /**
     * Copies the bytes of a `CFData` and wipes them in the data.
     *
     * @param data the data.
     * @return the bytes.
     * @since 1.0.0
     */
    public fun taken(data: MemorySegment): ByteArray {
        val content = contentOf(data)
        val bytes = content.toArray(ValueLayout.JAVA_BYTE)
        wipe(data)
        return bytes
    }

    /**
     * Overwrites the bytes of a `CFData` with zeros.
     *
     * @param data the data.
     * @since 1.0.0
     */
    public fun wipe(data: MemorySegment) {
        contentOf(data).fill(0)
    }

    /**
     * Releases what Core Foundation created.
     *
     * @param instance the object.
     * @since 1.0.0
     */
    public fun release(instance: MemorySegment) {
        Foreign.run(symbol("CFRelease"), listOf(instance))
    }

    private fun copied(string: MemorySegment, length: Long): String? {
        val size = length * UTF_8_BYTES + 1
        return Arena.ofConfined().use { arena ->
            val buffer = arena.allocate(size)
            val copied = Foreign.integer(symbol("CFStringGetCString"), listOf(string, buffer, size, UTF_8))
            buffer.getString(0).takeIf { copied and BYTE_MASK != 0 }
        }
    }

    private fun isOfType(instance: MemorySegment, type: String): Boolean =
        Foreign.long(symbol("CFGetTypeID"), listOf(instance)) == Foreign.long(symbol(type), emptyList())

    private fun contentOf(data: MemorySegment): MemorySegment {
        val length = Foreign.long(symbol("CFDataGetLength"), listOf(data))
        return Foreign.pointer(symbol("CFDataGetBytePtr"), listOf(data)).reinterpret(length)
    }

    /**
     * Finds a function of Core Foundation.
     *
     * @param name the name of the function.
     * @return its address.
     * @throws NoSuchElementException if there is no such function.
     * @since 1.0.0
     */
    public fun symbol(name: String): MemorySegment = library.find(name).orElseThrow()
}
