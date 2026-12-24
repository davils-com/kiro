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

package com.davils.kiro.platform.web.fixture

import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

internal class QuietHost : AutoCloseable {
    private val server = ServerSocket(0, BACKLOG, InetAddress.getLoopbackAddress())

    val visits: AtomicInteger = AtomicInteger()

    val origin: String = "http://127.0.0.1:${server.localPort}"

    init {
        val _ = thread(isDaemon = true, name = "quiet-host") {
            val _ = runCatching { while (true) attend() }
        }
    }

    override fun close() {
        server.close()
    }

    private fun attend() {
        server.accept().use { val _ = visits.incrementAndGet() }
    }

    private companion object {
        const val BACKLOG: Int = 50
    }
}
