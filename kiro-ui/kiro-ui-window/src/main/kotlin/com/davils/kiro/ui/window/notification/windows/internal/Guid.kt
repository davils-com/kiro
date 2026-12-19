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

package com.davils.kiro.ui.window.notification.windows.internal

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

private const val SIZE: Int = 16

private const val MIDDLE: Int = 16

private const val HIGH: Int = 32

private const val MASK: Long = 0xFFFF

internal object Guid {
    fun bytesOf(id: UUID): ByteArray {
        val most = id.mostSignificantBits
        val buffer = ByteBuffer.allocate(SIZE).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt((most ushr HIGH).toInt())
        buffer.putShort((most ushr MIDDLE).toShort())
        buffer.putShort(most.toShort())
        buffer.order(ByteOrder.BIG_ENDIAN).putLong(id.leastSignificantBits)
        return buffer.array()
    }

    fun of(bytes: ByteArray): UUID {
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val high = buffer.getInt().toLong() shl HIGH
        val middle = buffer.getShort().toLong() and MASK shl MIDDLE
        val low = buffer.getShort().toLong() and MASK
        return UUID(high or middle or low, buffer.order(ByteOrder.BIG_ENDIAN).getLong())
    }
}
