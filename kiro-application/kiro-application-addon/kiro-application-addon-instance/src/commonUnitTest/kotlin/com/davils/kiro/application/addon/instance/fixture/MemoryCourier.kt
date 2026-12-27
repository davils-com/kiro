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

package com.davils.kiro.application.addon.instance.fixture

import com.davils.kiro.application.addon.instance.internal.Courier
import com.davils.kiro.application.addon.instance.internal.Link
import com.davils.kiro.application.addon.instance.internal.Listener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration

internal class MemoryCourier : Courier {
    private val servers: MutableStateFlow<Map<String, MemoryListener>> = MutableStateFlow(emptyMap())

    var isBindRefused: Boolean = false

    var isDeaf: Boolean = false

    var onListen: suspend () -> Unit = {}

    val listening: Int get() = servers.value.size

    override suspend fun listen(name: String, frameBytes: Int): Listener? {
        if (isBindRefused || name in servers.value) return null
        val listener = MemoryListener(frameBytes) { servers.update { current -> current - name } }
        servers.update { current -> current + (name to listener) }
        onListen()
        return listener
    }

    override suspend fun connect(name: String, timeout: Duration): Link? {
        if (isDeaf) return null
        return servers.value[name]?.connect()
    }

    suspend fun awaitServer(): MemoryListener {
        val found = withTimeout(WAIT) { servers.first { current -> current.isNotEmpty() } }
        return found.values.first()
    }
}
