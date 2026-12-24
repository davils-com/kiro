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

package com.davils.kiro.platform.video.frame.internal

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
internal class FramePool {
    private val free = AtomicReference<List<ByteArray>>(emptyList())

    fun take(size: Int): ByteArray {
        while (true) {
            val known = free.load()
            val found = known.firstOrNull { bytes -> bytes.size == size } ?: return ByteArray(size)
            val rest = known.filter { bytes -> bytes !== found && bytes.size == size }
            if (free.compareAndSet(expectedValue = known, newValue = rest)) return found
        }
    }

    fun give(bytes: ByteArray) {
        val known = free.load()
        val isRoom = known.size < MOST
        if (isRoom) {
            val _ = free.compareAndSet(expectedValue = known, newValue = known + bytes)
        }
    }

    private companion object {
        const val MOST: Int = 4
    }
}
