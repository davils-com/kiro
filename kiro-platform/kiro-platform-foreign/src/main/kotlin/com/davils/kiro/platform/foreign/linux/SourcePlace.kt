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

package com.davils.kiro.platform.foreign.linux

import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import java.lang.foreign.MemorySegment
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

internal class SourcePlace(private val bytes: NativeBytes) {
    private val place = AtomicLong()

    val position: Long get() = place.get()

    init {
        open[bytes.handle.address()] = this
    }

    fun move(to: Long) {
        place.set(to)
    }

    fun read(at: Long, into: MemorySegment): Int = bytes.read(at = at, into = into)

    fun give(into: MemorySegment, taking: (Long, Int) -> Boolean): Boolean {
        val at = place.get()
        val count = read(at = at, into = into)
        val isTaken = count > 0 && taking(at, count)
        if (isTaken) place.compareAndSet(at, at + count)
        return count > 0
    }

    fun close() {
        val _ = open.remove(bytes.handle.address())
    }

    companion object {
        private val open: MutableMap<Long, SourcePlace> = ConcurrentHashMap()

        fun of(handle: MemorySegment): SourcePlace? = open[handle.address()]
    }
}
