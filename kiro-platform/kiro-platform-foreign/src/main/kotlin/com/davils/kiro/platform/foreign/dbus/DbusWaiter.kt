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
import com.davils.kore.core.failure.isolated
import java.util.concurrent.CompletableFuture

internal class DbusWaiter(private val onLate: ((DbusMessage) -> Unit)?) {
    val answer: CompletableFuture<DbusMessage?> = CompletableFuture()

    val isKept: Boolean get() = onLate != null

    fun take(message: DbusMessage) {
        if (!answer.complete(message)) late(message)
    }

    fun end() {
        val _ = answer.complete(null)
    }

    fun leave() {
        if (answer.complete(null)) return
        val missed = runCatching { answer.getNow(null) }
        missed.getOrNull()?.let(::late)
    }

    override fun toString(): String = "DbusWaiter(isDone=${answer.isDone})"

    private fun late(message: DbusMessage) {
        onLate?.let { hand -> val _ = isolated { hand(message) } }
        message.closeFds()
    }
}
