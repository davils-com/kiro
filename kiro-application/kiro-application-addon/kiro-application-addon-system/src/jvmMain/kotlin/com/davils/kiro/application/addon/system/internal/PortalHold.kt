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

import com.davils.kiro.application.addon.system.InhibitReason
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

internal class PortalHold(
    private val flags: Int,
    private val reason: InhibitReason,
    private val onClosed: (PortalHold) -> Unit,
) : AutoCloseable {
    private val isClosed: AtomicBoolean = AtomicBoolean(false)
    private val release: AtomicReference<(() -> Unit)?> = AtomicReference(null)

    suspend fun take(bus: PortalBus): Boolean {
        val taken = bus.inhibit(flags, reason) ?: return false
        release.set(taken)
        if (isClosed.get()) letGo()
        return true
    }

    override fun close() {
        if (!isClosed.compareAndSet(false, true)) return
        onClosed(this)
        letGo()
    }

    override fun toString(): String = "PortalHold(flags=$flags, isClosed=${isClosed.get()})"

    private fun letGo() {
        release.getAndSet(null)?.invoke()
    }
}
