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
import java.io.ByteArrayOutputStream

private const val BYTE_BITS: Int = 8

private const val INT: Int = 4

private const val STRUCT: Int = 8

private const val NULL: Char = '\u0000'

/**
 * Writes values in the order and the alignment of the bus, in little endian.
 *
 * @since 1.0.0
 */
@DavilsInternal
public class DbusWriter {
    private val bytes: ByteArrayOutputStream = ByteArrayOutputStream()

    /**
     * Fills up to a multiple of [boundary] bytes.
     *
     * @param boundary the alignment.
     * @since 1.0.0
     */
    public fun align(boundary: Int) {
        while (bytes.size() % boundary != 0) byte(0)
    }

    /**
     * Writes a byte.
     *
     * @param value the byte.
     * @since 1.0.0
     */
    public fun byte(value: Int) {
        bytes.write(value)
    }

    /**
     * Writes an integer of 32 bits.
     *
     * @param value the integer.
     * @since 1.0.0
     */
    public fun int(value: Int) {
        align(INT)
        repeat(INT) { index -> byte(value ushr index * BYTE_BITS) }
    }

    /**
     * Writes an integer of 64 bits, `x` or `t`.
     *
     * @param value the integer; an unsigned one is handed over with the same bits.
     * @since 1.0.0
     */
    public fun long(value: Long) {
        align(STRUCT)
        repeat(Long.SIZE_BYTES) { index -> byte((value ushr index * BYTE_BITS).toInt()) }
    }

    /**
     * Writes a number with a fraction, `d`.
     *
     * @param value the number.
     * @since 1.0.0
     */
    public fun double(value: Double) {
        long(value.toRawBits())
    }

    /**
     * Writes the index of a file descriptor, `h`, into the descriptors of the message.
     *
     * @param index the index.
     * @since 1.0.0
     */
    public fun fd(index: Int) {
        int(index)
    }

    /**
     * Writes a structure, aligned to eight bytes.
     *
     * @param write writes the members.
     * @since 1.0.0
     */
    public fun struct(write: DbusWriter.() -> Unit) {
        align(STRUCT)
        write()
    }

    /**
     * Writes a truth value.
     *
     * @param value the value.
     * @since 1.0.0
     */
    public fun boolean(value: Boolean) {
        int(1.takeIf { value } ?: 0)
    }

    /**
     * Writes a text or the path of an object.
     *
     * @param value the text.
     * @throws DbusException if the text holds a null character, for which a bus ends the connection.
     * @since 1.0.0
     */
    public fun string(value: String) {
        if (NULL in value) throw DbusException("A text holds a null character")
        val text = value.encodeToByteArray()
        int(text.size)
        raw(text)
        byte(0)
    }

    /**
     * Writes the types of values.
     *
     * @param value the types.
     * @since 1.0.0
     */
    public fun signature(value: String) {
        byte(value.length)
        raw(value.encodeToByteArray())
        byte(0)
    }

    /**
     * Writes an array of texts or of paths.
     *
     * @param values the texts.
     * @since 1.0.0
     */
    public fun strings(values: List<String>) {
        array(INT) { values.forEach(::string) }
    }

    /**
     * Writes a value with its type.
     *
     * @param signature the type.
     * @param write writes the value.
     * @since 1.0.0
     */
    public fun variant(signature: String, write: DbusWriter.() -> Unit) {
        signature(signature)
        write()
    }

    /**
     * Writes a dictionary of values of any type, `a{sv}`.
     *
     * @param entries the type and the writer of every value by its key.
     * @since 1.0.0
     */
    public fun dictionary(entries: Map<String, Pair<String, DbusWriter.() -> Unit>>) {
        array(STRUCT) {
            entries.forEach { [key, value] ->
                align(STRUCT)
                string(key)
                variant(signature = value.first, write = value.second)
            }
        }
    }

    /**
     * Writes a dictionary of texts.
     *
     * @param entries the texts by their key.
     * @since 1.0.0
     */
    public fun pairs(entries: Map<String, String>) {
        array(STRUCT) {
            entries.forEach { [key, value] ->
                align(STRUCT)
                string(key)
                string(value)
            }
        }
    }

    /**
     * Writes an array.
     *
     * @param boundary the alignment of an element.
     * @param write writes the elements.
     * @since 1.0.0
     */
    public fun array(boundary: Int, write: DbusWriter.() -> Unit) {
        align(INT)
        val start = bytes.size() + INT
        val padding = (boundary - start % boundary) % boundary
        val content = DbusWriter()
        repeat((start + padding) % STRUCT) { content.byte(0) }
        val offset = content.bytes.size()
        content.write()
        val written = content.toByteArray()
        int(written.size - offset)
        align(boundary)
        bytes.write(written, offset, written.size - offset)
    }

    /**
     * Writes an array of bytes.
     *
     * @param value the bytes.
     * @since 1.0.0
     */
    public fun bytes(value: ByteArray) {
        int(value.size)
        raw(value)
    }

    /**
     * Writes bytes as they are.
     *
     * @param value the bytes.
     * @since 1.0.0
     */
    public fun raw(value: ByteArray) {
        bytes.write(value, 0, value.size)
    }

    /**
     * Returns what was written.
     *
     * @return a copy of the bytes.
     * @since 1.0.0
     */
    public fun toByteArray(): ByteArray = bytes.toByteArray()
}
