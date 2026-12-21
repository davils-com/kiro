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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val INT: Int = 4

private const val STRUCT: Int = 8

private const val SHORT_MASK: Int = 0xFFFF

private const val BYTE_MASK: Int = 0xFF

private const val MAX_VARIANTS: Int = 4

private val HeaderTypes: Map<Int, String> = mapOf(
    DbusMessage.PATH to "o",
    DbusMessage.INTERFACE to "s",
    DbusMessage.MEMBER to "s",
    DbusMessage.ERROR_NAME to "s",
    DbusMessage.REPLY_SERIAL to "u",
    DbusMessage.DESTINATION to "s",
    DbusMessage.SENDER to "s",
    DbusMessage.SIGNATURE to "g",
    DbusMessage.UNIX_FDS to "u",
)

/**
 * Reads values in the order and the alignment of the bus. A length that leaves the message is refused, and so is a
 * value that lies deeper than [DbusSignature.MAX_DEPTH] containers.
 *
 * @param bytes the bytes.
 * @param order their byte order.
 * @constructor Reads [bytes] from the first on.
 * @since 1.0.0
 */
@DavilsInternal
public class DbusReader(bytes: ByteArray, order: ByteOrder) {
    private val buffer: ByteBuffer = ByteBuffer.wrap(bytes).order(order)
    private var variants: Int = 0

    private val truths: Map<Int, Boolean> = mapOf(0 to false, 1 to true)

    private val basics: Map<Char, () -> Any> = mapOf(
        'y' to { byte() and BYTE_MASK },
        'b' to { truths[int()] ?: throw DbusException("A truth value is neither 0 nor 1") },
        'n' to { fixed(Short.SIZE_BYTES) { found -> found.getShort().toInt() } },
        'q' to { fixed(Short.SIZE_BYTES) { found -> found.getShort().toInt() and SHORT_MASK } },
        'i' to ::int,
        'u' to ::int,
        'x' to ::long,
        't' to ::long,
        'd' to { fixed(Long.SIZE_BYTES, ByteBuffer::getDouble) },
        'h' to ::fd,
        's' to ::string,
        'o' to ::string,
        'g' to ::signature,
    )

    /**
     * Skips to a multiple of [boundary] bytes.
     *
     * @param boundary the alignment.
     * @since 1.0.0
     */
    public fun align(boundary: Int) {
        val padding = (boundary - buffer.position() % boundary) % boundary
        ensure(padding)
        buffer.position(buffer.position() + padding)
    }

    /**
     * Reads a byte.
     *
     * @return the byte.
     * @since 1.0.0
     */
    public fun byte(): Int {
        if (!buffer.hasRemaining()) throw DbusException("A message ends too early")
        return buffer.get().toInt()
    }

    /**
     * Reads an integer of 32 bits, `i` or `u`.
     *
     * @return the integer.
     * @since 1.0.0
     */
    public fun int(): Int = fixed(INT, ByteBuffer::getInt)

    /**
     * Reads an integer of 64 bits, `x` or `t`; an unsigned one keeps its bits.
     *
     * @return the integer.
     * @since 1.0.0
     */
    public fun long(): Long = fixed(STRUCT, ByteBuffer::getLong)

    /**
     * Reads the index of a file descriptor, `h`, into the descriptors of its message.
     *
     * @return the index.
     * @since 1.0.0
     */
    public fun fd(): Int = int()

    /**
     * Reads a text or the path of an object.
     *
     * @return the text.
     * @since 1.0.0
     */
    public fun string(): String {
        val length = int()
        return text(length)
    }

    /**
     * Reads an array of bytes.
     *
     * @return the bytes.
     * @since 1.0.0
     */
    public fun bytes(): ByteArray {
        val length = int()
        return taken(length)
    }

    /**
     * Reads the types of values.
     *
     * @return the types.
     * @since 1.0.0
     */
    public fun signature(): String {
        val length = byte() and BYTE_MASK
        return text(length)
    }

    /**
     * Reads an array of texts or of paths.
     *
     * @return the texts.
     * @since 1.0.0
     */
    public fun strings(): List<String> {
        val length = int()
        val end = endOf(length)
        return buildList { while (buffer.position() < end) add(string()) }
    }

    /**
     * Reads a dictionary of texts.
     *
     * @return the texts by their key.
     * @since 1.0.0
     */
    public fun pairs(): Map<String, String> {
        val length = int()
        align(STRUCT)
        val end = endOf(length)
        return buildMap {
            while (buffer.position() < end) {
                align(STRUCT)
                val key = string()
                this[key] = string()
            }
        }
    }

    /**
     * Reads a dictionary of values of any type, `a{sv}`.
     *
     * @return the values by their key.
     * @throws DbusException if a value breaks the protocol.
     * @since 1.0.0
     */
    public fun variants(): Map<String, Any?> {
        val length = int()
        align(STRUCT)
        val end = endOf(length)
        return buildMap {
            while (buffer.position() < end) {
                align(STRUCT)
                val key = string()
                this[key] = value(1)
            }
        }
    }

    /**
     * Reads a structure, aligned to eight bytes.
     *
     * @param T the type of the result.
     * @param read reads the members.
     * @return what [read] returned.
     * @since 1.0.0
     */
    public fun <T> struct(read: DbusReader.() -> T): T {
        align(STRUCT)
        return read()
    }

    /**
     * Reads one value of a complete type: a number, a truth value, a text, the index of a descriptor, an array as a
     * list, `ay` as bytes, a dictionary as a map, a structure as a list or a variant as its value.
     *
     * @param type the complete type, such as `a{sv}` or `(uo)`.
     * @return the value.
     * @throws DbusException if the type is not one complete type or the value breaks the protocol.
     * @since 1.0.0
     */
    public fun read(type: String): Any? {
        if (!DbusSignature.isSingle(type)) throw DbusException("A type is not one complete type")
        return typed(type, 0)
    }

    /**
     * Reads the fields of a header. A field Kiro does not know is skipped, a known one of another type is refused.
     *
     * @return the known fields by their code.
     * @throws DbusException if a field breaks the protocol.
     * @since 1.0.0
     */
    public fun fields(): Map<Int, Any> {
        val length = int()
        align(STRUCT)
        val end = endOf(length)
        return buildMap {
            while (buffer.position() < end) {
                align(STRUCT)
                val code = byte() and BYTE_MASK
                val type = signature()
                val expected = HeaderTypes[code]
                if (expected != null && expected != type) throw DbusException("A header field has another type")
                if (!DbusSignature.isSingle(type)) throw DbusException("A header field has no complete type")
                val value = typed(type, 1)
                if (expected != null && value != null) this[code] = value
            }
        }
    }

    /**
     * Reads a value with its type, through at most four variants in each other.
     *
     * @param depth how many containers surround it.
     * @return the value.
     * @throws DbusException if its type is not one complete type, it lies too deeply or breaks the protocol.
     * @since 1.0.0
     */
    public fun value(depth: Int = 0): Any? {
        val isShallow = depth <= DbusSignature.MAX_DEPTH && variants <= MAX_VARIANTS
        if (!isShallow) throw DbusException("A value is nested too deeply")
        val kind = signature()
        if (!DbusSignature.isSingle(kind)) throw DbusException("A variant has no complete type")
        variants++
        try {
            return typed(kind, depth)
        } finally {
            variants--
        }
    }

    private fun typed(type: String, depth: Int): Any? {
        if (depth > DbusSignature.MAX_DEPTH) throw DbusException("A value is nested too deeply")
        val code = type.first()
        val basic = basics[code]
        if (basic != null) return basic()
        val container = Container.entries.first { entry -> entry.code == code }
        return when (container) {
            Container.Variant -> value(depth + 1)
            Container.Array -> array(type.substring(startIndex = 1), depth + 1)
            Container.Struct -> members(type, depth + 1)
        }
    }

    private fun members(type: String, depth: Int): List<Any?> {
        val members = DbusSignature.split(type.substring(startIndex = 1, endIndex = type.length - 1))
        return struct { members.map { member -> typed(member, depth) } }
    }

    private fun array(element: String, depth: Int): Any {
        val length = int()
        align(DbusSignature.alignmentOf(element.first()))
        val end = endOf(length)
        val special = mapOf<Char, () -> Any>('y' to { taken(length) }, '{' to { entries(element, end, depth) })
        val read = special[element.first()]?.invoke() ?: items(element, end, depth)
        if (buffer.position() != end) throw DbusException("An array has another length than its elements")
        return read
    }

    private fun items(element: String, end: Int, depth: Int): List<Any?> =
        buildList { while (buffer.position() < end) add(typed(element, depth)) }

    private fun entries(entry: String, end: Int, depth: Int): Map<Any?, Any?> {
        val key = entry.substring(startIndex = 1, endIndex = 2)
        val value = entry.substring(startIndex = 2, endIndex = entry.length - 1)
        return buildMap {
            while (buffer.position() < end) {
                align(STRUCT)
                val found = typed(key, depth + 1)
                this[found] = typed(value, depth + 1)
            }
        }
    }

    private fun <T> fixed(size: Int, read: (ByteBuffer) -> T): T {
        align(size)
        ensure(size)
        return read(buffer)
    }

    private fun endOf(length: Int): Int {
        val isInside = length in 0..buffer.remaining()
        if (!isInside) throw DbusException("An array is longer than its message")
        return buffer.position() + length
    }

    private fun text(length: Int): String {
        val isInside = length >= 0 && length < buffer.remaining()
        if (!isInside) throw DbusException("A text is longer than its message")
        val bytes = taken(length)
        if (byte() != 0) throw DbusException("A text does not end with a null byte")
        return bytes.decodeToString()
    }

    private fun taken(length: Int): ByteArray {
        val isInside = length in 0..buffer.remaining()
        if (!isInside) throw DbusException("A value is longer than its message")
        val bytes = ByteArray(length)
        buffer.get(bytes)
        return bytes
    }

    private fun ensure(count: Int) {
        if (count > buffer.remaining()) throw DbusException("A message ends too early")
    }

    private enum class Container(val code: Char) {
        Variant(code = 'v'),
        Array(code = 'a'),
        Struct(code = '('),
    }
}
