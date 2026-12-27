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

private const val LITTLE: Byte = 'l'.code.toByte()

private const val BIG: Byte = 'B'.code.toByte()

private const val BODY_OFFSET: Int = 4

private const val SERIAL_OFFSET: Int = 8

private const val FIELDS_OFFSET: Int = 12

private const val ALIGNMENT: Long = 8

private const val PREFIX: Long = 16

private const val MAX_FIELDS: Long = 67_108_864

private const val MAX_MESSAGE: Long = 134_217_728

private val Orders: Map<Byte, ByteOrder> = mapOf(LITTLE to ByteOrder.LITTLE_ENDIAN, BIG to ByteOrder.BIG_ENDIAN)

internal class DbusFrame(prefix: ByteArray) {
    val order: ByteOrder = orderOf(prefix)

    private val buffer: ByteBuffer = ByteBuffer.wrap(prefix).order(order)

    val type: Int = prefix[1].toInt()

    val flags: Int = prefix[2].toInt()

    val serial: Int = buffer.getInt(SERIAL_OFFSET)

    val body: Long = Integer.toUnsignedLong(buffer.getInt(BODY_OFFSET))

    val fields: Long = Integer.toUnsignedLong(buffer.getInt(FIELDS_OFFSET))

    val header: Long = (fields + ALIGNMENT - 1) / ALIGNMENT * ALIGNMENT

    init {
        val isFramed = fields <= MAX_FIELDS && PREFIX + header + body <= MAX_MESSAGE
        if (!isFramed) throw DbusException("A message is larger than the protocol allows")
    }

    fun isWithin(limit: Int): Boolean = fields <= limit && body <= limit

    override fun toString(): String = "DbusFrame(type=$type)"

    companion object {
        fun orderOf(bytes: ByteArray): ByteOrder =
            Orders[bytes.first()] ?: throw DbusException("A message has an unknown byte order")
    }
}
