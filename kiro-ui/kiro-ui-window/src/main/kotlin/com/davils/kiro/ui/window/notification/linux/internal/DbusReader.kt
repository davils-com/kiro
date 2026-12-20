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

package com.davils.kiro.ui.window.notification.linux.internal

import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val INT: Int = 4

private const val STRUCT: Int = 8

private const val MAX_DEPTH: Int = 4

internal class DbusReader(bytes: ByteArray, order: ByteOrder) {
    private val buffer: ByteBuffer = ByteBuffer.wrap(bytes).order(order)

    private val readers: Map<String, () -> Any> =
        mapOf("s" to ::string, "o" to ::string, "g" to ::signature, "u" to ::int)

    private val values: Map<String, () -> Any> =
        mapOf("b" to ::truth, "u" to ::int, "i" to ::int, "d" to ::double, "s" to ::string)

    fun align(boundary: Int) {
        val padding = (boundary - buffer.position() % boundary) % boundary
        skip(padding)
    }

    fun byte(): Int = buffer.get().toInt()

    fun int(): Int {
        align(INT)
        return buffer.getInt()
    }

    fun string(): String {
        val length = int()
        return text(length)
    }

    fun signature(): String {
        val length = byte()
        return text(length)
    }

    fun strings(): List<String> {
        val length = int()
        val end = buffer.position() + length
        return buildList { while (buffer.position() < end) add(string()) }
    }

    fun fields(): Map<Int, Any> {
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

    fun value(depth: Int = 0): Any? {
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
        val bytes = ByteArray(length)
        buffer.get(bytes)
        skip(1)
        return bytes.decodeToString()
    }

    private fun skip(count: Int) {
        if (count > buffer.remaining()) throw DbusException("A message ends too early")
        buffer.position(buffer.position() + count)
    }
}
