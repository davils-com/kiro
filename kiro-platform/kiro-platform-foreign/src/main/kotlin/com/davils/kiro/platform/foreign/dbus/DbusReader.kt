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

private const val MAX_DEPTH: Int = 4

/**
 * Reads values in the order and the alignment of the bus. A length that leaves the message is refused.
 *
 * @param bytes the bytes.
 * @param order their byte order.
 * @constructor Reads [bytes] from the first on.
 * @since 1.0.0
 */
@DavilsInternal
public class DbusReader(bytes: ByteArray, order: ByteOrder) {
    private val buffer: ByteBuffer = ByteBuffer.wrap(bytes).order(order)

    private val readers: Map<String, () -> Any> =
        mapOf("s" to ::string, "o" to ::string, "g" to ::signature, "u" to ::int)

    private val values: Map<String, () -> Any> =
        mapOf("b" to ::truth, "u" to ::int, "i" to ::int, "d" to ::double, "s" to ::string)

    /**
     * Skips to a multiple of [boundary] bytes.
     *
     * @param boundary the alignment.
     * @since 1.0.0
     */
    public fun align(boundary: Int) {
        val padding = (boundary - buffer.position() % boundary) % boundary
        skip(padding)
    }

    /**
     * Reads a byte.
     *
     * @return the byte.
     * @since 1.0.0
     */
    public fun byte(): Int = buffer.get().toInt()

    /**
     * Reads an integer of 32 bits.
     *
     * @return the integer.
     * @since 1.0.0
     */
    public fun int(): Int {
        align(INT)
        return buffer.getInt()
    }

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
        val length = byte()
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
        val end = buffer.position() + length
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
        val end = buffer.position() + length
        return buildMap {
            while (buffer.position() < end) {
                align(STRUCT)
                val key = string()
                this[key] = string()
            }
        }
    }

    /**
     * Reads the fields of a header.
     *
     * @return the fields by their code.
     * @since 1.0.0
     */
    public fun fields(): Map<Int, Any> {
        val length = int()
        val end = buffer.position() + length
        return buildMap {
            while (buffer.position() < end) {
                align(STRUCT)
                val code = byte()
                this[code] = variant()
            }
        }
    }

    /**
     * Reads a value with its type, through at most four variants in each other.
     *
     * @param depth how many variants surround it.
     * @return the value, or `null` if its type is none this reader knows.
     * @since 1.0.0
     */
    public fun value(depth: Int = 0): Any? {
        if (depth > MAX_DEPTH) throw DbusException("A value is nested too deeply")
        val kind = signature()
        if (kind == "v") return value(depth + 1)
        return values[kind]?.invoke()
    }

    private fun truth(): Boolean = int() != 0

    private fun double(): Double {
        align(STRUCT)
        return buffer.getDouble()
    }

    private fun variant(): Any {
        val read = readers[signature()] ?: throw DbusException("A header field has an unknown type")
        return read()
    }

    private fun text(length: Int): String {
        val isInside = length >= 0 && length < buffer.remaining()
        if (!isInside) throw DbusException("A text is longer than its message")
        val bytes = taken(length)
        skip(1)
        return bytes.decodeToString()
    }

    private fun taken(length: Int): ByteArray {
        val isInside = length in 0..buffer.remaining()
        if (!isInside) throw DbusException("A value is longer than its message")
        val bytes = ByteArray(length)
        buffer.get(bytes)
        return bytes
    }

    private fun skip(count: Int) {
        if (count > buffer.remaining()) throw DbusException("A message ends too early")
        buffer.position(buffer.position() + count)
    }
}
