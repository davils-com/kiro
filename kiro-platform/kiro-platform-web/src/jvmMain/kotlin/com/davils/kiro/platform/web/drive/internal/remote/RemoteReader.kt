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

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal class RemoteReader(content: ByteArray) {
    private val content: ByteBuffer = ByteBuffer.wrap(content).order(ByteOrder.LITTLE_ENDIAN)

    fun flag(): Boolean = byte() != 0

    fun byte(): Int = content.get().toInt() and BYTE

    fun number(): Int = content.getInt()

    fun wide(): Long = content.getLong()

    fun decimal(): Double {
        val value = content.getDouble()
        check(value.isFinite()) { "The engine wrote a number without an end" }
        return value
    }

    fun text(): String {
        val size = number()
        check(size in 0..content.remaining()) { "The engine wrote a text of $size bytes" }
        val bytes = ByteArray(size)
        content.get(bytes)
        return bytes.decodeToString()
    }

    private companion object {
        const val BYTE: Int = 0xFF
    }
}
