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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.SystemCapability
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

internal class Opened {
    private val closeables: MutableList<AutoCloseable> = CopyOnWriteArrayList()
    private val claimed: MutableSet<SystemCapability> = ConcurrentHashMap.newKeySet()

    val capabilities: Set<SystemCapability> get() = claimed.toSet()

    fun add(closeable: AutoCloseable?, vararg capabilities: SystemCapability) {
        val found = closeable ?: return
        closeables += found
        claimed += capabilities
    }

    fun claim(vararg capabilities: SystemCapability) {
        claimed += capabilities
    }

    fun <T> orClosed(open: () -> T): T {
        val opened = runCatching(open)
        opened.onFailure { close() }
        return opened.getOrThrow()
    }

    fun close() {
        closeables.reversed().forEach { closeable -> val _ = runCatching { closeable.close() } }
        closeables.clear()
    }

    override fun toString(): String = "Opened(closeables=${closeables.size}, capabilities=${claimed.size})"
}
