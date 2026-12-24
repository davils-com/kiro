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

package com.davils.kiro.platform.audio.decode.internal

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.source.MediaReader
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal class ByteFeed(private val reader: MediaReader) {
    private var bytes = ByteArray(CAPACITY)
    private var start = 0
    private var end = 0
    private var base = 0L
    private var isOver = false

    val size: Long? get() = reader.size

    val position: Long get() = base + start

    val available: Int get() = end - start

    val array: ByteArray get() = bytes

    val offset: Int get() = start

    suspend fun fill(count: Int): Boolean {
        if (count > Limits.WINDOW) throw AudioException(AudioFailureReason.TooLarge, position)
        val isLacking = available < count && !isOver
        if (isLacking) load(count)
        return available >= count
    }

    private suspend fun load(count: Int) {
        makeRoom(count)
        while (available < count && !isOver) {
            currentCoroutineContext().ensureActive()
            val read = readable(position = base + end) {
                reader.read(at = base + end, into = bytes, offset = end, length = bytes.size - end)
            }
            isOver = read <= 0
            if (!isOver) end += read
        }
    }

    suspend fun require(count: Int) {
        if (!fill(count)) throw AudioException(AudioFailureReason.Damaged, position + available)
    }

    suspend fun take(count: Int): ByteArray {
        require(count)
        val taken = bytes.copyOfRange(fromIndex = start, toIndex = start + count)
        skip(count)
        return taken
    }

    operator fun get(index: Int): Int = bytes[start + index].toInt() and BYTE

    fun skip(count: Int) {
        start += count
    }

    fun moveTo(position: Long) {
        val target = position - base
        if (target in 0..end) {
            start = target.toInt()
            return
        }
        base = position
        start = 0
        end = 0
        isOver = false
    }

    private fun makeRoom(count: Int) {
        if (bytes.size - start >= count) return
        val target = bytes.takeIf { array -> array.size >= count } ?: ByteArray(count + CAPACITY)
        bytes.copyInto(destination = target, destinationOffset = 0, startIndex = start, endIndex = end)
        bytes = target
        base += start
        end -= start
        start = 0
    }

    private companion object {
        const val CAPACITY: Int = 64 * 1024
        const val BYTE: Int = 0xFF
    }
}
