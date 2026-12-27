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
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

internal class DbusOpening {
    private val transport: AtomicReference<DbusTransport?> = AtomicReference(null)
    private val isGivenUp: AtomicBoolean = AtomicBoolean(false)

    fun opened(found: DbusTransport) {
        transport.set(found)
        if (!isGivenUp.get()) return
        found.close()
        throw DbusException("Nobody waits for the connection any more")
    }

    fun giveUp() {
        isGivenUp.set(true)
        transport.get()?.close()
    }

    override fun toString(): String = "DbusOpening(isGivenUp=${isGivenUp.get()})"
}
