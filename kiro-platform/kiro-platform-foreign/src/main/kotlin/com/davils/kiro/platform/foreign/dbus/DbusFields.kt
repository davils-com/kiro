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

private const val STRUCT: Int = 8

private const val MAX_NESTING: Int = 64

private const val TEXT: String = "s"

private const val NUMBER: String = "u"

private val Types: Map<Int, String> = mapOf(
    DbusMessage.PATH to "o",
    DbusMessage.INTERFACE to TEXT,
    DbusMessage.MEMBER to TEXT,
    DbusMessage.ERROR_NAME to TEXT,
    DbusMessage.REPLY_SERIAL to NUMBER,
    DbusMessage.DESTINATION to TEXT,
    DbusMessage.SENDER to TEXT,
    DbusMessage.SIGNATURE to "g",
    DbusMessage.UNIX_FDS to NUMBER,
)

private val Readers: Map<Char, DbusFields.() -> Any?> = mapOf(
    'u' to { int() },
    's' to { text() },
    'o' to { text() },
    'g' to { signature() },
)

private val Sizes: Map<Char, Int> = mapOf(
    'y' to Byte.SIZE_BYTES,
    'b' to Int.SIZE_BYTES,
    'n' to Short.SIZE_BYTES,
    'q' to Short.SIZE_BYTES,
    'i' to Int.SIZE_BYTES,
    'u' to Int.SIZE_BYTES,
    'h' to Int.SIZE_BYTES,
    'x' to Long.SIZE_BYTES,
    't' to Long.SIZE_BYTES,
    'd' to Long.SIZE_BYTES,
)

internal class DbusFields(
    private val source: DbusSource,
    private val order: ByteOrder,
    private val longestText: Int = Int.MAX_VALUE,
) {
    fun read(end: Long): Map<Int, Any> {
        val found = buildMap {
            while (source.position < end) {
                align(STRUCT)
                val code = source.byte()
                fieldOf(code)?.let { value -> this[code] = value }
            }
        }
        if (source.position != end) throw DbusException("The fields of a header have another length than told")
        return found
    }

    override fun toString(): String = "DbusFields"

    private fun fieldOf(code: Int): Any? {
        val type = singleOf(signature())
        val expected = Types[code]
        if (expected != null && expected != type) throw DbusException("A header field has another type")
        if (expected != null) return Readers[type.first()]?.invoke(this)
        pass(type, 1)
        return null
    }

    private fun pass(type: String, depth: Int) {
        if (depth > MAX_NESTING) throw DbusException("A value is nested too deeply")
        val size = Sizes[type.first()] ?: return passOther(type, depth)
        align(size)
        source.pass(size.toLong())
    }

    private fun passOther(type: String, depth: Int) {
        when (type.first()) {
            's', 'o' -> passText()
            'g' -> source.pass(source.byte() + 1L)
            'v' -> pass(singleOf(signature()), depth + 1)
            'a' -> passArray(type)
            '(' -> passStruct(type, depth)
        }
    }

    private fun passText() {
        source.pass(length() + 1)
    }

    private fun passArray(type: String) {
        val length = length()
        align(DbusSignature.alignmentOf(type[1]))
        source.pass(length)
    }

    private fun passStruct(type: String, depth: Int) {
        align(STRUCT)
        val members = DbusSignature.split(type.substring(startIndex = 1, endIndex = type.length - 1))
        members.forEach { member -> pass(member, depth + 1) }
    }

    private fun singleOf(type: String): String {
        if (!DbusSignature.isSingle(type)) throw DbusException("A header field has no complete type")
        return type
    }

    fun text(): String? {
        val length = length()
        if (length < longestText) return ended(length.toInt())
        source.pass(length + 1)
        return null
    }

    fun signature(): String = ended(source.byte())

    private fun ended(length: Int): String {
        val bytes = source.take(length)
        if (source.byte() != 0) throw DbusException("A text does not end with a null byte")
        return bytes.decodeToString()
    }

    private fun length(): Long = Integer.toUnsignedLong(int())

    fun int(): Int {
        align(Int.SIZE_BYTES)
        val bytes = ByteBuffer.wrap(source.take(Int.SIZE_BYTES))
        return bytes.order(order).getInt()
    }

    private fun align(boundary: Int) {
        source.pass((boundary - source.position % boundary) % boundary)
    }
}
