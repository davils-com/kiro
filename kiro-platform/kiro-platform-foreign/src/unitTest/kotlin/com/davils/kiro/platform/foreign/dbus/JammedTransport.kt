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
import java.util.concurrent.CountDownLatch

class JammedTransport(private val piped: DbusTransport) : DbusTransport by piped {
    private val closed: CountDownLatch = CountDownLatch(1)

    @Volatile
    var isJammed: Boolean = false

    override fun write(bytes: ByteArray, fds: List<UnixFd>) {
        if (isJammed) closed.await()
        piped.write(bytes, fds)
    }

    override fun close() {
        closed.countDown()
        piped.close()
    }
}
