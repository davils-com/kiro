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

package com.davils.kiro.platform.terminal.process.internal

private const val MOST: Int = 16_777_216

internal class PendingBytes(private val limit: Int = MOST) {
    private val parts: ArrayDeque<ByteArray> = ArrayDeque()
    private var start: Int = 0
    private var size: Int = 0

    val isEmpty: Boolean get() = synchronized(parts) { parts.isEmpty() }

    fun add(bytes: ByteArray): Boolean = synchronized(parts) {
        val isFine = bytes.isNotEmpty() && size + bytes.size <= limit
        if (isFine) {
            parts.addLast(bytes)
            size += bytes.size
        }
        isFine
    }

    fun next(most: Int): ByteArray? = synchronized(parts) {
        val first = parts.firstOrNull() ?: return null
        first.copyOfRange(fromIndex = start, toIndex = minOf(a = first.size, b = start + most))
    }

    fun drop(count: Int) {
        synchronized(parts) {
            val first = parts.firstOrNull() ?: return
            start += count
            size -= count
            if (start < first.size) return
            parts.removeFirst()
            start = 0
        }
    }
}
