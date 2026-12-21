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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private const val POLL: Int = 100

@DavilsPlatformBinding
internal class FdListener(path: String) : DbusListener {
    private val fd: Int = PosixSockets.listen(path)
    private val polling: ReentrantLock = ReentrantLock()

    @Volatile
    private var isOpen: Boolean = true

    override fun accept(): DbusTransport? {
        while (isOpen) {
            val accepted = polling.withLock { PosixSockets.accept(server = fd, timeoutMillis = POLL) }
            if (accepted != null) return FdTransport(accepted)
        }
        return null
    }

    @Synchronized
    override fun close() {
        if (!isOpen) return
        isOpen = false
        polling.withLock { PosixSockets.close(fd) }
    }
}
