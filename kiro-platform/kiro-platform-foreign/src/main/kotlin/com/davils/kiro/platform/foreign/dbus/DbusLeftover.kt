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

private const val CHUNK: Int = 65_536

private const val LONGEST_TEXT: Int = 4_096

private const val BYTE_MASK: Int = 0xFF

internal class DbusLeftover(private val frame: DbusFrame, private val transport: DbusTransport) : DbusSource {
    private val end: Long = DbusMessage.PREFIX + frame.fields
    private var unread: Long = frame.header
    private var chunk: ByteArray = ByteArray(0)
    private var offset: Int = 0

    override var position: Long = DbusMessage.PREFIX.toLong()
        private set

    fun skipped(): DbusMessage {
        val fields = DbusFields(source = this, order = frame.order, longestText = LONGEST_TEXT)
        val found = fields.read(end)
        drain(unread + frame.body)
        return DbusMessage(
            type = frame.type,
            serial = frame.serial,
            fields = found,
            order = frame.order,
            flags = frame.flags,
        )
    }

    override fun byte(): Int {
        ensure(1)
        if (offset == chunk.size) fill()
        position++
        return chunk[offset++].toInt() and BYTE_MASK
    }

    override fun take(count: Int): ByteArray {
        ensure(count.toLong())
        return ByteArray(count) { byte().toByte() }
    }

    override fun pass(count: Long) {
        ensure(count)
        val target = position + count
        while (position < target) {
            if (offset == chunk.size) fill()
            val step = minOf(a = target - position, b = (chunk.size - offset).toLong())
            offset += step.toInt()
            position += step
        }
    }

    override fun toString(): String = "DbusLeftover(position=$position)"

    private fun ensure(count: Long) {
        if (count > end - position) throw DbusException("A header field is longer than its header")
    }

    private fun fill() {
        val count = minOf(a = unread, b = CHUNK.toLong())
        chunk = transport.read(count.toInt())
        unread -= count
        offset = 0
    }

    private tailrec fun drain(count: Long) {
        if (count <= 0) return
        val step = minOf(a = count, b = CHUNK.toLong())
        val _ = transport.read(step.toInt())
        drain(count - step)
    }
}
