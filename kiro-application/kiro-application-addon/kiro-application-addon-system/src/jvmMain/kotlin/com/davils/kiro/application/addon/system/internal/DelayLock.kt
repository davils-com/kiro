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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.platform.foreign.dbus.UnixFd
import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.atomic.AtomicReference

@Suppress("MissingUseCall")
internal class DelayLock(
    private val capability: SystemCapability,
    private val claims: Claims,
    private val take: suspend () -> UnixFd?,
) {
    private val held: AtomicReference<UnixFd?> = AtomicReference(null)

    @Volatile
    private var isClosed: Boolean = false

    suspend fun renew() {
        if (isClosed || held.get() != null) return
        val taken = take()
        held.set(taken)
        claims.set(capability, isOffered = taken != null)
        if (isClosed) handOver()?.close()
    }

    fun handOver(): UnixFd? = held.getAndSet(null)

    fun close() {
        isClosed = true
        handOver()?.close()
    }

    override fun toString(): String = "DelayLock($capability, isHeld=${held.get() != null})"
}
