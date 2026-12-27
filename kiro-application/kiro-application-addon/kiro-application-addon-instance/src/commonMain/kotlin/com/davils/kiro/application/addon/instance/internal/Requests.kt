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

package com.davils.kiro.application.addon.instance.internal

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.io.bytestring.ByteString

internal class Requests(private val capacity: Int) {
    private val guard: Mutex = Mutex()
    private val known: ArrayDeque<ByteString> = ArrayDeque()

    suspend fun isFirst(id: ByteString): Boolean = guard.withLock {
        if (id in known) return@withLock false
        if (known.size >= capacity) known.removeFirst()
        known.addLast(id)
        true
    }

    suspend fun forget(id: ByteString) {
        guard.withLock { val _ = known.remove(id) }
    }
}
