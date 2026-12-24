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

package com.davils.kiro.platform.web.drive.internal.remote

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal class RemoteMessage(val command: RemoteCommand) {
    private val content = ByteArrayOutputStream()

    init {
        content.writeBytes(ByteArray(Int.SIZE_BYTES))
        content.write(command.code)
    }

    fun flag(value: Boolean): RemoteMessage = apply { content.write(1.takeIf { value } ?: 0) }

    fun byte(value: Int): RemoteMessage = apply { content.write(value) }

    fun number(value: Int): RemoteMessage = whole(littleEndian(Int.SIZE_BYTES).putInt(value))

    fun wide(value: Long): RemoteMessage = whole(littleEndian(Long.SIZE_BYTES).putLong(value))

    fun decimal(value: Double): RemoteMessage = whole(littleEndian(Double.SIZE_BYTES).putDouble(value))

    fun text(value: String): RemoteMessage = bytes(value.replace(oldValue = NOTHING, newValue = "").encodeToByteArray())

    fun bytes(value: ByteArray): RemoteMessage {
        number(value.size)
        content.writeBytes(value)
        return this
    }

    fun sealed(): ByteArray {
        val message = content.toByteArray()
        littleEndian(message).putInt(message.size - Int.SIZE_BYTES)
        return message
    }

    private fun whole(value: ByteBuffer): RemoteMessage = apply { content.writeBytes(value.array()) }

    private fun littleEndian(size: Int): ByteBuffer = littleEndian(ByteArray(size))

    private fun littleEndian(place: ByteArray): ByteBuffer = ByteBuffer.wrap(place).order(ByteOrder.LITTLE_ENDIAN)

    private companion object {
        const val NOTHING: String = "\u0000"
    }
}
